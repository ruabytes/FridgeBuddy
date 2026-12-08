
from django.contrib import admin
from .models import Food, FoodImage


@admin.register(Food)
class FoodAdmin(admin.ModelAdmin):
    list_display = (
        "id",
        "name",
        "quantity",
        "status",
        "added_date",
        "updated_date",
    )

    list_filter = ("status",)
    search_fields = ("name",)


@admin.register(FoodImage)
class FoodImageAdmin(admin.ModelAdmin):
    list_display = (
        "id",
        "title",
        "uploaded_at",
    )

    search_fields = ("title",)
    list_filter = ("uploaded_at",)
