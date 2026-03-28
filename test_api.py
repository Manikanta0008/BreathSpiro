import requests
import json

url = "http://127.0.0.1:8000/api/sessions/"
data = {
    "device_id": "test_device",
    "username": "test_user",
    "completed_cycles": 3,
    "breath_count": 3,
    "total_cycles": 10,
    "session_duration_sec": 120,
    "inhale_accuracy": 95,
    "hold_accuracy": 90,
    "exhale_accuracy": 85,
    "overall_accuracy": 90
}

try:
    response = requests.post(url, json=data)
    print(f"Status: {response.status_code}")
    print(f"Response: {response.text}")
except Exception as e:
    print(f"Error: {e}")
