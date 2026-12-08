
from django.urls import path, include
from rest_framework.routers import DefaultRouter

from .views import FoodViewSet, DetectionEventViewSet, FoodImageViewSet

router = DefaultRouter()

router.register(
    "foods",
    FoodViewSet,
    basename="food"
)

router.register(
    "detections",
    DetectionEventViewSet,
    basename="detection"
)

router.register(
    "images",
    FoodImageViewSet,
    basename="image"
)

urlpatterns = [
    path("", include(router.urls)),
]
