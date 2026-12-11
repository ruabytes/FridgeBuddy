
# FridgeBuddy – AI-Based Smart Refrigerator Management System

## 1. Project Overview

FridgeBuddy is an AI-based smart refrigerator management system that integrates YOLO object detection, a Django REST API backend, and a native Android application.

The system detects changes in food quantities by comparing refrigerator images, stores detection results on the Django server, and allows users to monitor and update their food inventory through the Android application.

## 2. System Architecture

Edge System (YOLO)
    ↓
Service System (Django REST API)
    ↓
Client System (Android Application)

The Edge System detects food objects and calculates quantity changes. The Service System stores food information, images, and detection events. The Client System retrieves and displays the information through REST APIs.

## 3. Technologies Used

- Python
- YOLOv5nu
- Ultralytics
- Django
- Django REST Framework
- SQLite
- Android Studio
- Java
- XML
- REST API
- Git and GitHub

## 4. Main Features

### F1. Food Inventory Management

- Display food names, quantities, and statuses.
- Add and manage food inventory.
- Monitor available, added, and removed food items.

### F2. AI Food Detection History

- Compare refrigerator images before and after changes.
- Detect food objects using YOLO.
- Calculate changes in food quantities.
- Store and display detection events.

### F3. Inventory Synchronization

- Retrieve AI detection results from the Django server.
- Allow users to confirm inventory synchronization.
- Update food quantities through the REST API.

### Additional Features

- User authentication.
- Refrigerator image gallery.
- Android-based graphical user interface.
- Communication between YOLO, Django, and Android.

## 5. Repository Structure

    FridgeBuddy/
    ├── edge/
    │   ├── detect_food.py
    │   └── send_detection.py
    ├── foods/
    ├── fridgebuddy_backend/
    ├── Client_System/
    │   └── fridgeBuddy_finalproject/
    ├── manage.py
    ├── .gitignore
    └── README.md

## 6. Installation and Execution

### 6.1 Clone the Repository

    git clone https://github.com/ruabytes/FridgeBuddy.git
    cd FridgeBuddy

### 6.2 Create a Python Virtual Environment

    python3 -m venv venv
    source venv/bin/activate

### 6.3 Install Python Libraries

    pip install django djangorestframework ultralytics requests pillow

### 6.4 Configure Django

Set the DJANGO_SECRET_KEY environment variable using your own secure secret key.

    python manage.py migrate
    python manage.py createsuperuser
    python manage.py runserver

Local server address:

    http://127.0.0.1:8000/

### 6.5 Run the Edge System

Prepare the before and after refrigerator images in the expected input directory.

Make sure the YOLOv5nu model weights are available.

From the repository root, run:

    python edge/detect_food.py

Configure the FRIDGEBUDDY_API_TOKEN environment variable using a valid authentication token before sending detection results.

    python edge/send_detection.py

### 6.6 Run the Android Application

1. Open Android Studio.
2. Open Client_System/fridgeBuddy_finalproject.
3. Synchronize the Gradle project.
4. Start the Android Emulator.
5. Connect the emulator to the local Django server.

    adb reverse tcp:8000 tcp:8000

6. Run the application.
7. Log in using a valid Django user account.
8. Check food inventory, detection history, and refrigerator images.

## 7. REST API Endpoints

| Endpoint | Description |
| --- | --- |
| /api/token/ | User authentication |
| /api/foods/ | Food inventory management |
| /api/detections/ | AI detection events |
| /api/images/ | Refrigerator images |

## 8. Experimental Results

The system was tested using refrigerator images containing oranges.

| Item | Result |
| --- | --- |
| Detected food | orange_0341 |
| Before quantity | 5 |
| After quantity | 3 |
| Quantity change | 2 |
| Detection status | REMOVED |
| Detection API response | HTTP 201 |
| Data retrieval response | HTTP 200 |

The detection result was transmitted from the Edge System to the Django server and displayed in the Android application. Inventory synchronization was also tested through the Android interface.

## 9. Troubleshooting

The following issues were encountered during implementation:

- Missing Django secret key.
- Missing API authentication token.
- Android Emulator connection issues.
- Unsupported HTTP DELETE requests.
- Git repository initialization issues.

These issues were addressed through environment configuration, authentication settings, ADB reverse port forwarding, Django database management, and Git initialization.

## 10. Limitations and Future Improvements

- Improve food detection accuracy.
- Support more food categories.
- Reduce incorrect object classifications.
- Improve automatic inventory synchronization.
- Deploy the Django backend to a cloud service.

The current system has been tested in a local development environment.

## 11. Security

Passwords, API tokens, secret keys, local databases, and unnecessary build files must not be uploaded to GitHub.

Required environment variables:

- DJANGO_SECRET_KEY
- FRIDGEBUDDY_API_TOKEN

Actual secret values must be configured separately.

## 12. Developer

- Name: THEINT THEINT THU
- Student ID: 2025100341
- University: Kyung Hee University
- Project: FridgeBuddy
- Semester: Fall 2026

## 13. Source Code

https://github.com/ruabytes/FridgeBuddy


## Cloud Deployment Verification (2026-12-11)

Primary cloud: PythonAnywhere
https://ruabytes.pythonanywhere.com/api/foods/

Backup cloud: Render
https://fridgebuddy.onrender.com/api/foods/

Verified on PythonAnywhere:
- Django API authenticated login succeeded.
- POST /api/foods/ returned HTTP 201 Created.
- GET /api/foods/ returned HTTP 200 OK.
- Android displayed PA_Test_0341 with quantity 3.

The API requires authentication. HTTP 401 without login is expected.
The complete YOLO-to-PythonAnywhere-to-Android detection flow
has not yet been verified.
Earlier local-test results remain documented separately.
