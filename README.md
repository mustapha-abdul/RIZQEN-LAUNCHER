# RIZQEN SCAN

An Android document scanner for capturing paper pages, correcting perspective, recognising printed text on-device, and combining multiple pages into an A4 PDF.

## First implementation
- Camera capture and image import
- OpenCV page-edge detection and perspective correction
- Colour and grayscale scan modes
- On-device OCR using ML Kit
- Multi-page A4 PDF export and Android sharing
- OCR text exported to a companion TXT file
- GitHub Actions builds a debug APK on pushes to main and manual runs

## Build artifact
Open the repository's **Actions** tab, select the latest successful **Build RIZQEN SCAN APK** run, and download the **RIZQEN-SCAN-APK** artifact.

## Current limitation
The PDF pages are image-based in this first implementation. OCR text is saved separately as TXT; selectable/searchable text embedded inside the PDF is a follow-up enhancement. Edge detection works best with a visible page boundary, good lighting, and a contrasting background.