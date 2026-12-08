
from django.db import models


class Food(models.Model):

    STATUS_CHOICES = [
        ("AVAILABLE", "Available"),
        ("ADDED", "Added"),
        ("REMOVED", "Removed"),
    ]

    name = models.CharField(max_length=100)
    quantity = models.PositiveIntegerField(default=1)

    status = models.CharField(
        max_length=20,
        choices=STATUS_CHOICES,
        default="AVAILABLE"
    )

    added_date = models.DateTimeField(auto_now_add=True)
    updated_date = models.DateTimeField(auto_now=True)

    def __str__(self):
        return f"{self.name} ({self.status})"


class DetectionEvent(models.Model):

    food_name = models.CharField(max_length=100)
    before_count = models.PositiveIntegerField(default=0)
    after_count = models.PositiveIntegerField(default=0)
    quantity_changed = models.PositiveIntegerField(default=0)
    status = models.CharField(max_length=20)
    detected_at = models.DateTimeField(auto_now_add=True)

    def __str__(self):
        return f"{self.food_name} - {self.status}"


class FoodImage(models.Model):

    title = models.CharField(max_length=100)
    description = models.TextField(blank=True)
    image = models.ImageField(upload_to="food_images/")
    uploaded_at = models.DateTimeField(auto_now_add=True)

    def __str__(self):
        return self.title
