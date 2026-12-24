package com.rizqen.scan

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import org.opencv.android.OpenCVLoader
import org.opencv.android.Utils
import org.opencv.core.*
import org.opencv.imgproc.Imgproc
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.Executors
import kotlin.math.max
import kotlin.math.min

class MainActivity : AppCompatActivity() {
 data class Page(val bitmap: Bitmap, val text: String)
 private val pages = mutableListOf<Page>()
 private lateinit var preview: PreviewView
 private lateinit var status: TextView
 private lateinit var count: TextView
 private lateinit var capture: Button
 private var imageCapture: ImageCapture? = null
 private var mono = false
 private val executor = Executors.newSingleThreadExecutor()
 private val ocr by lazy { TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS) }

 private val cameraPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) {
  if (it) startCamera() else message("Camera permission is required to scan.")
 }
 private val imagePicker = registerForActivityResult(ActivityResultContracts.GetContent()) { uri -> uri?.let { importImage(it) } }

 override fun onCreate(savedInstanceState: Bundle?) {
  super.onCreate(savedInstanceState)
  OpenCVLoader.initLocal()
  makeUi()
  if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) startCamera()
  else cameraPermission.launch(Manifest.permission.CAMERA)
 }
 private fun makeUi() {
  val root = LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(dp(16),dp(18),dp(16),dp(12)); setBackgroundColor(Color.rgb(16,17,20)) }
  root.addView(TextView(this).apply { text="RIZQEN SCAN"; textSize=24f; letterSpacing=.1f; typeface=Typeface.DEFAULT_BOLD; setTextColor(Color.rgb(224,195,133)) })
  root.addView(TextView(this).apply { text="A clearer way to turn paper into PDF."; textSize=13f; setTextColor(Color.LTGRAY); setPadding(0,dp(4),0,dp(12)) })
  preview=PreviewView(this).apply { implementationMode=PreviewView.ImplementationMode.COMPATIBLE; scaleType=PreviewView.ScaleType.FILL_CENTER }
  root.addView(preview,LinearLayout.LayoutParams(-1,0,1f).apply { bottomMargin=dp(8) })
  status=TextView(this).apply { text="Place the whole page inside the frame."; textSize=13f; gravity=Gravity.CENTER; setTextColor(Color.LTGRAY); setPadding(0,dp(5),0,dp(5)) }
  root.addView(status)
  count=TextView(this).apply { text="No pages yet"; textSize=12f; gravity=Gravity.CENTER; setTextColor(Color.rgb(224,195,133)); setPadding(0,dp(4),0,dp(8)) }
  root.addView(count)
  capture=button("CAPTURE PAGE") { takePhoto() }
  root.addView(capture,LinearLayout.LayoutParams(-1,dp(52)).apply { bottomMargin=dp(7) })
  val row=LinearLayout(this)
  row.addView(button("Import image") { imagePicker.launch("image/*") },LinearLayout.LayoutParams(0,dp(46),1f).apply { rightMargin=dp(4) })
  row.addView(button(if(mono) "Colour mode" else "B&W mode") { mono=!mono; (it as Button).text=if(mono) "Colour mode" else "B&W mode"; message("Scan mode updated.") },LinearLayout.LayoutParams(0,dp(46),1f).apply { leftMargin=dp(4) })
  root.addView(row)
  val bottom=LinearLayout(this).apply { setPadding(0,dp(7),0,0) }
  bottom.addView(button("Clear") { pages.clear(); updateCount() },LinearLayout.LayoutParams(0,dp(48),1f).apply { rightMargin=dp(4) })
  bottom.addView(button("CREATE A4 PDF") { makePdf() },LinearLayout.LayoutParams(0,dp(48),1f).apply { leftMargin=dp(4) })
  root.addView(bottom)
  setContentView(root)
 }
 private fun button(label:String, action:(View)->Unit)=Button(this).apply {
  text=label; isAllCaps=false; textSize=13f; setTextColor(Color.rgb(20,20,20))
  backgroundTintList=android.content.res.ColorStateList.valueOf(Color.rgb(224,195,133)); setOnClickListener(action)
 }
 private fun startCamera() {
  val future=ProcessCameraProvider.getInstance(this)
  future.addListener({
   val provider=future.get()
   val p=Preview.Builder().build().also { it.setSurfaceProvider(preview.surfaceProvider) }
   imageCapture=ImageCapture.Builder().setCaptureMode(ImageCapture.CAPTURE_MODE_MAXIMIZE_QUALITY).build()
   try { provider.unbindAll(); provider.bindToLifecycle(this,CameraSelector.DEFAULT_BACK_CAMERA,p,imageCapture); message("Ready. Keep the page flat and well lit.") }
   catch(e:Exception) { message("Camera could not start: ${e.localizedMessage}") }
  },ContextCompat.getMainExecutor(this))
 }
 private fun takePhoto() {
  val cap=imageCapture ?: run { message("Camera is still starting."); return }
  capture.isEnabled=false
  val file=File(cacheDir,"scan_${System.currentTimeMillis()}.jpg")
  cap.takePicture(ImageCapture.OutputFileOptions.Builder(file).build(),executor,object:ImageCapture.OnImageSavedCallback {
   override fun onImageSaved(result:ImageCapture.OutputFileResults) { runOnUiThread { BitmapFactory.decodeFile(file.absolutePath)?.let { process(it) } ?: run { capture.isEnabled=true; message("Could not read captured image.") } } }
   override fun onError(error:ImageCaptureException) { runOnUiThread { capture.isEnabled=true; message("Capture failed. Please try again.") } }
  })
 }
 private fun importImage(uri:Uri) {
  try { contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it)?.let(::process) } }
  catch(e:Exception) { message("Could not import that image.") }
 }
 private fun process(bitmap:Bitmap) {
  capture.isEnabled=false; message("Detecting page edges and recognising text…")
  executor.execute {
   val fixed=try { rectify(bitmap) } catch(_:Exception) { bitmap }
   val output=if(mono) grayscale(fixed) else fixed
   ocr.process(InputImage.fromBitmap(output,0))
    .addOnSuccessListener { result -> runOnUiThread { pages.add(Page(output,result.text)); capture.isEnabled=true; updateCount(); message("Page added. Text recognised on this device.") } }
    .addOnFailureListener { runOnUiThread { pages.add(Page(output,"")); capture.isEnabled=true; updateCount(); message("Page added. OCR was unavailable for this image.") } }
  }
 }
 private fun rectify(bitmap:Bitmap):Bitmap {
  if(!OpenCVLoader.initLocal()) return bitmap
  val src=Mat(); Utils.bitmapToMat(bitmap,src)
  val gray=Mat(); Imgproc.cvtColor(src,gray,Imgproc.COLOR_RGBA2GRAY)
  Imgproc.GaussianBlur(gray,gray,Size(5.0,5.0),0.0)
  val edges=Mat(); Imgproc.Canny(gray,edges,55.0,160.0)
  val contours=ArrayList<MatOfPoint>(); Imgproc.findContours(edges,contours,Mat(),Imgproc.RETR_LIST,Imgproc.CHAIN_APPROX_SIMPLE)
  var corners:Array<Point>?=null; var largest=0.0
  contours.forEach { contour ->
   val curve=MatOfPoint2f(*contour.toArray()); val approx=MatOfPoint2f()
   Imgproc.approxPolyDP(curve,approx,Imgproc.arcLength(curve,true)*.02,true)
   if(approx.total()==4L) { val area=Imgproc.contourArea(MatOfPoint(*approx.toArray())); if(area>largest && area>src.cols()*src.rows()*.12) { largest=area; corners=approx.toArray() } }
  }
  val pts=corners
  if(pts==null) { src.release(); gray.release(); edges.release(); return bitmap }
  val q=sortCorners(pts!!)
  val w=max(dist(q[0],q[1]),dist(q[2],q[3])).toInt().coerceAtLeast(1)
  val h=(w*1.4142).toInt().coerceAtLeast(1)
  val a=MatOfPoint2f(*q); val b=MatOfPoint2f(Point(0.0,0.0),Point(w.toDouble(),0.0),Point(w.toDouble(),h.toDouble()),Point(0.0,h.toDouble()))
  val transform=Imgproc.getPerspectiveTransform(a,b); val warped=Mat()
  Imgproc.warpPerspective(src,warped,transform,Size(w.toDouble(),h.toDouble()),Imgproc.INTER_CUBIC)
  val result=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888); Utils.matToBitmap(warped,result)
  src.release(); gray.release(); edges.release(); warped.release(); transform.release(); a.release(); b.release()
  return result
 }
 private fun sortCorners(p:Array<Point>):Array<Point> {
  val sums=p.map{it.x+it.y}; val diffs=p.map{it.y-it.x}
  return arrayOf(p[sums.indexOf(sums.minOrNull())],p[diffs.indexOf(diffs.minOrNull())],p[sums.indexOf(sums.maxOrNull())],p[diffs.indexOf(diffs.maxOrNull())])
 }
 private fun dist(a:Point,b:Point)=kotlin.math.hypot(a.x-b.x,a.y-b.y)
 private fun grayscale(src:Bitmap):Bitmap {
  val out=Bitmap.createBitmap(src.width,src.height,Bitmap.Config.ARGB_8888)
  val paint=Paint().apply { colorFilter=ColorMatrixColorFilter(ColorMatrix().apply { setSaturation(0f) }) }
  Canvas(out).drawBitmap(src,0f,0f,paint); return out
 }
 private fun makePdf() {
  if(pages.isEmpty()) { message("Capture or import a page first."); return }
  val doc=PdfDocument()
  pages.forEachIndexed { i,page ->
   val p=doc.startPage(PdfDocument.PageInfo.Builder(595,842,i+1).create())
   p.canvas.drawColor(Color.WHITE)
   val scale=min(555f/page.bitmap.width,802f/page.bitmap.height)
   val width=page.bitmap.width*scale; val height=page.bitmap.height*scale
   val left=(595f-width)/2; val top=(842f-height)/2
   p.canvas.drawBitmap(page.bitmap,null,RectF(left,top,left+width,top+height),Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
   doc.finishPage(p)
  }
  val filename="RIZQEN_SCAN_${SimpleDateFormat("yyyyMMdd_HHmmss",Locale.US).format(Date())}.pdf"
  val folder=getExternalFilesDir(null) ?: filesDir
  val file=File(folder,filename)
  try {
   FileOutputStream(file).use { doc.writeTo(it) }; doc.close()
   File(folder,filename.removeSuffix(".pdf")+"_OCR.txt").writeText(pages.mapIndexed { i,p -> "PAGE ${i+1}\n${p.text}" }.joinToString("\n\n"))
   val uri=FileProvider.getUriForFile(this,"com.rizqen.scan.provider",file)
   val share=Intent(Intent.ACTION_SEND).apply { type="application/pdf"; putExtra(Intent.EXTRA_STREAM,uri); putExtra(Intent.EXTRA_SUBJECT,"Scanned document"); addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION) }
   message("A4 PDF created. OCR text is saved in a companion TXT file.")
   startActivity(Intent.createChooser(share,"Share scanned PDF"))
  } catch(e:Exception) { doc.close(); message("PDF creation failed: ${e.localizedMessage}") }
 }
 private fun updateCount() { count.text=if(pages.isEmpty()) "No pages yet" else "${pages.size} page(s) ready for A4 PDF" }
 private fun message(value:String) { status.text=value }
 private fun dp(v:Int)=(v*resources.displayMetrics.density).toInt()
 override fun onDestroy() { super.onDestroy(); executor.shutdown(); ocr.close() }
}