# HAZARDX: AI Based Road Hazard Detection Mobile Application

## Overview
HazardX is an AI-powered Android application developed to identify road hazards using deep learning and computer vision. It integrates a YOLOv8n object detection model with an Android application to enable camera-based, real-time road hazard detection. The application processes live camera frames, identifies selected road hazard categories, and visualises detected objects through bounding boxes, class labels, and confidence scores. The trained model is deployed on-device using ONNX Runtime.

## Key Features
1. Real-time road hazard detection through the smartphone camera using CameraX and on-device YOLOv8n inference with ONNX Runtime.
2. Detection of eight hazard categories: Fallen Tree, Pothole, Sinkhole, Cement Mixer, Open Manhole, Animals, Debris and Heavy Vehicle.
3. Visualisation of detected hazards through bounding boxes, class labels and confidence scores, with confidence filtering and Non-Maximum Suppression (NMS).
4. Video-based hazard analysis with selectable frame sampling intervals, detection progress tracking and balanced or strict filtering modes.
5. Video analysis summaries featuring total detections, frames analysed, category wise counts, highest confidence scores and a timestamp based detection timeline with annotated frame previews.
6. Local detection history with session timestamps, duration, hazard counts and confidence scores, along with individual and complete history deletion.
7. Android application interface featuring a home dashboard, splash screen, sign-in and registration screens, profile and settings pages, and application navigation.

## Supported Hazard Categories
The Android application supports detection of the following eight classes:
1. Fallen Tree
2. Pothole
3. Sinkhole
4. Cement Mixer
5. Open Manhole
6. Animals
7. Debris
8. Heavy Vehicle

## Technology Stack
| Category | Technologies |
|---|---|
| Programming Languages | Python, Kotlin |
| Deep Learning & Computer Vision | YOLOv8n, PyTorch, OpenCV |
| Model Deployment & Inference | ONNX, ONNX Runtime |
| Android Development | Android Studio, Jetpack Compose |
| Camera Integration | CameraX |
| Dataset Preparation & Model Training | Kaggle |

## System Workflow
1. Collection, annotation and preprocessing of road hazard image datasets.
2. Development and training of the YOLOv8n object detection model using Python and PyTorch.
3. Evaluation of the trained model using precision, recall and mAP metrics.
4. Conversion of the trained model into ONNX format for deployment.
5. Capturing real-time road scenes through the smartphone camera using CameraX.
6. Reprocessing of camera frames, including resizing, RGB conversion and normalisation.
7. Performing on-device model inference to identify potential road hazards.
8. Applying confidence filtering and Non-Maximum Suppression (NMS) to refine detection results.
9. Displaying detected hazards using bounding boxes, class labels and confidence scores.
10. Saving eligible detection sessions in local history for future reference.

## Model Performance
The trained YOLOv8n model achieved the following validation results:
| Evaluation Metric | Result |
|---|---:|
| Precision | 79.56% |
| Recall | 74.52% |
| mAP@50 | 70.56% |
| mAP@50–95 | 50.28% |

## Android Application
The Android application was developed using Kotlin and Jetpack Compose, with CameraX for camera access and ONNX Runtime for on-device model execution. The integrated application successfully performs live camera-based hazard detection and displays the corresponding detection results.

## Future Scope
1. Improving detection accuracy and localisation performance.
2. Enhancing detection under varying lighting and weather conditions.
3. Optimising model inference for different Android devices.
4. Further development of image analysis, video analysis and detection analytics.

## Application Screenshots

### Splash Screen
![HazardX Splash Screen](screenshots/home%20page.jpeg)

### Sign In Screen
![HazardX Sign In](screenshots/sign%20in%20page.jpeg)

### Home Dashboard
![HazardX Dashboard](screenshots/dashboard.jpg)

### Detection History
![HazardX Detection History](screenshots/detection%20history.jpg)

