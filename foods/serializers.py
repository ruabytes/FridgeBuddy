
from rest_framework import serializers
from .models import Food, DetectionEvent, FoodImage


class FoodSerializer(serializers.ModelSerializer):
    class Meta:
        model = Food
        fields = [
            "id",
            "name",
            "quantity",
            "status",
            "added_date",
            "updated_date",
        ]
        read_only_fields = [
            "id",
            "added_date",
            "updated_date",
        ]


class DetectionEventSerializer(serializers.ModelSerializer):
    class Meta:
        model = DetectionEvent
        fields = [
            "id",
            "food_name",
            "before_count",
            "after_count",
            "quantity_changed",
            "status",
            "detected_at",
        ]
        read_only_fields = [
            "id",
            "detected_at",
        ]


class FoodImageSerializer(serializers.ModelSerializer):
    class Meta:
        model = FoodImage
        fields = [
            "id",
            "title",
            "description",
            "image",
            "uploaded_at",
        ]
        read_only_fields = [
            "id",
            "uploaded_at",
        ]
