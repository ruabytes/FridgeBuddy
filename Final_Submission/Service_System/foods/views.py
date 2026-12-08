
from rest_framework import viewsets
from rest_framework.permissions import IsAuthenticated

from .models import Food, DetectionEvent
from .serializers import FoodSerializer, DetectionEventSerializer


# Android food list API
class FoodViewSet(viewsets.ModelViewSet):
    queryset = Food.objects.all().order_by("-id")
    serializer_class = FoodSerializer
    permission_classes = [IsAuthenticated]


# YOLO detection history API
class DetectionEventViewSet(viewsets.ModelViewSet):
    queryset = DetectionEvent.objects.all().order_by("-detected_at")
    serializer_class = DetectionEventSerializer
    permission_classes = [IsAuthenticated]

    http_method_names = [
        "get",
        "post",
        "head",
        "options",
    ]


from rest_framework import viewsets
from rest_framework.permissions import IsAuthenticated
from rest_framework.parsers import MultiPartParser, FormParser

from .models import FoodImage
from .serializers import FoodImageSerializer


class FoodImageViewSet(viewsets.ModelViewSet):
    queryset = FoodImage.objects.all().order_by("-uploaded_at")
    serializer_class = FoodImageSerializer
    permission_classes = [IsAuthenticated]
    parser_classes = [MultiPartParser, FormParser]
