import requests
import json

try:
    # 1. Check Search for 'maison'
    print("--- Searching for 'maison' ---")
    r = requests.get('http://localhost:8080/api/search?q=maison')
    if r.status_code == 200:
        data = r.json()
        print(json.dumps(data, indent=2))
    else:
        print(f"Error: {r.status_code}")

    # 2. Check all services to see coordinates and categories
    print("\n--- All Services (First 5) ---")
    r = requests.get('http://localhost:8080/api/services')
    if r.status_code == 200:
        data = r.json()
        for s in data[:5]:
            print(json.dumps(s, indent=2))
    else:
        print(f"Error: {r.status_code}")

except Exception as e:
    print(e)
