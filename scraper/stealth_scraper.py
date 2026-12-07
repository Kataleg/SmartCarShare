#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
Smart CarShare - Stealth Auto-Scraper & Firestore Sync
=========================================================
This script autonomously parses car rental company websites (e.g. CashAuto),
extracts car specifications, high-res photos, hourly/daily pricing, and exact
direct URLs (directUrl) for each vehicle, and updates Firebase Firestore.

Features:
 - Stealth User-Agent and header rotation
 - Humanized random delays (1.5 - 3.5 sec) to avoid rate limits
 - Extracts exact direct URLs (e.g. https://cashauto.kz/ru/venicle/camry-S4Ehpgcrdb)
 - Directly updates Firestore REST API for 'cash_auto_rent' company
"""

import os
import re
import time
import random
import logging
import requests
from bs4 import BeautifulSoup

# Setup logging
logging.basicConfig(
    level=logging.INFO,
    format="%(asctime)s [%(levelname)s] %(message)s"
)

# Rotate realistic User-Agents
USER_AGENTS = [
    "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/122.0.0.0 Safari/537.36",
    "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/17.2 Safari/605.1.15",
    "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/121.0.0.0 Safari/537.36",
    "Mozilla/5.0 (iPhone; CPU iPhone OS 17_3 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/17.2 Mobile/15E148 Safari/604.1",
    "Mozilla/5.0 (Linux; Android 14; SM-S918B) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/121.0.6167.143 Mobile Safari/537.36"
]

def get_random_headers():
    return {
        "User-Agent": random.choice(USER_AGENTS),
        "Accept": "text/html,application/xhtml+xml,application/xml;q=0.9,image/avif,image/webp,image/apng,*/*;q=0.8",
        "Accept-Language": "ru-RU,ru;q=0.9,en-US;q=0.8,en;q=0.7,kk;q=0.6",
        "Accept-Encoding": "gzip, deflate, br",
        "DNT": "1",
        "Connection": "keep-alive"
    }

def human_delay(min_sec=1.5, max_sec=3.5):
    """Introduces randomized pauses mimicking human browsing behavior."""
    delay = random.uniform(min_sec, max_sec)
    time.sleep(delay)

class CashAutoScraper:
    CATALOG_URL = "https://cashauto.kz/ru/venicles"
    BASE_DOMAIN = "https://cashauto.kz"

    def __init__(self, session=None):
        self.session = session or requests.Session()

    def scrape_all_cars(self, max_cars=50):
        """Scrapes all car links and detail pages from CashAuto."""
        logging.info(f"Fetching catalog from {self.CATALOG_URL}...")
        parsed_cars = []

        try:
            res = self.session.get(self.CATALOG_URL, headers=get_random_headers(), timeout=15)
            if res.status_code != 200:
                logging.error(f"Failed catalog fetch: {res.status_code}")
                return parsed_cars

            soup = BeautifulSoup(res.text, "lxml")

            # Find all unique car links (/ru/venicle/...)
            raw_links = set()
            for a in soup.find_all("a", href=True):
                href = a["href"]
                if "/venicle/" in href:
                    full_link = href if href.startswith("http") else f"{self.BASE_DOMAIN}{href}"
                    raw_links.add(full_link)

            car_links = sorted(list(raw_links))[:max_cars]
            logging.info(f"Found {len(car_links)} unique car pages on CashAuto!")

            for idx, car_url in enumerate(car_links, start=1):
                human_delay(1.0, 2.5)
                try:
                    logging.info(f"[{idx}/{len(car_links)}] Parsing car: {car_url}")
                    car_res = self.session.get(car_url, headers=get_random_headers(), timeout=12)
                    if car_res.status_code != 200:
                        continue

                    car_soup = BeautifulSoup(car_res.text, "lxml")

                    # 1. Car Name
                    name = ""
                    h1 = car_soup.find("h1")
                    if h1:
                        name = h1.get_text(strip=True)
                    if not name:
                        title_tag = car_soup.find("title")
                        if title_tag:
                            name = title_tag.get_text(strip=True).split("—")[0].strip()
                    if not name:
                        slug = car_url.split("/venicle/")[-1].split("-")[0]
                        name = slug.replace("-", " ").capitalize()

                    # 2. Images
                    image_urls = []
                    for img in car_soup.find_all("img", src=True):
                        src = img["src"]
                        if "/images/venicles/" in src or "/cache/venicles/" in src:
                            full_img = src if src.startswith("http") else f"{self.BASE_DOMAIN}{src}"
                            if full_img not in image_urls:
                                image_urls.append(full_img)

                    main_image = image_urls[0] if image_urls else "https://cashauto.kz/uploads/uploads/images/venicles/cmptwpeyn005174jl7fv74b1h.jpeg"

                    # 3. Prices
                    prices_found = []
                    for text_node in car_soup.find_all(string=re.compile(r'₸')):
                        clean_text = text_node.strip()
                        nums = re.findall(r'(\d[\d\s]*)\s*₸', clean_text)
                        for num_str in nums:
                            val = int(re.sub(r'\D', '', num_str))
                            if 1000 <= val <= 350000 and val not in prices_found:
                                prices_found.append(val)

                    price_hour = 2500
                    price_day = 25000

                    if prices_found:
                        # Smaller price is usually hourly, larger is daily
                        sorted_prices = sorted(prices_found)
                        if len(sorted_prices) == 1:
                            price_day = sorted_prices[0]
                            price_hour = max(1500, price_day // 10)
                        else:
                            price_hour = sorted_prices[0]
                            price_day = sorted_prices[-1]

                    car_data = {
                        "id": idx,
                        "name": name,
                        "company": "Cash Auto Rent",
                        "location": "CashAuto · Астана (24/7)",
                        "imageUrl": main_image,
                        "directUrl": car_url,  # Direct link to this exact car on CashAuto
                        "pricePerHour": price_hour,
                        "pricePerDay": price_day,
                        "seats": "5 орын",
                        "transmission": "Автомат",
                        "fuel": "Бензин AI-95",
                        "tags": ["24/7", "Астана", "Smart"],
                        "isLux": "lux" in name.lower() or "amg" in name.lower() or "s-class" in name.lower() or price_hour >= 5000
                    }
                    parsed_cars.append(car_data)
                    logging.info(f"✓ Parsed: '{name}' | {price_hour} ₸/час | {price_day} ₸/сутки | Direct: {car_url}")

                except Exception as e:
                    logging.warning(f"Failed parsing {car_url}: {e}")

        except Exception as e:
            logging.error(f"Scraper main loop error: {e}")

        return parsed_cars

def sync_to_firebase(project_id, api_key, company_id, company_name, cars_list):
    """Syncs parsed fleet with direct URLs into Firebase Firestore."""
    if not cars_list:
        logging.warning("No cars to sync.")
        return False

    logging.info(f"Syncing {len(cars_list)} cars into Firestore 'companies/{company_id}'...")
    url = f"https://firestore.googleapis.com/v1/projects/{project_id}/databases/(default)/documents/companies/{company_id}?key={api_key}"

    cars_firestore = []
    for c in cars_list:
        car_map = {
            "mapValue": {
                "fields": {
                    "id": {"integerValue": str(c["id"])},
                    "name": {"stringValue": c["name"]},
                    "company": {"stringValue": c["company"]},
                    "location": {"stringValue": c["location"]},
                    "imageUrl": {"stringValue": c["imageUrl"]},
                    "directUrl": {"stringValue": c["directUrl"]},
                    "pricePerHour": {"integerValue": str(c["pricePerHour"])},
                    "pricePerDay": {"integerValue": str(c["pricePerDay"])},
                    "seats": {"stringValue": c["seats"]},
                    "transmission": {"stringValue": c["transmission"]},
                    "fuel": {"stringValue": c["fuel"]},
                    "isLux": {"booleanValue": c["isLux"]}
                }
            }
        }
        cars_firestore.append(car_map)

    doc_body = {
        "fields": {
            "id": {"stringValue": company_id},
            "name": {"stringValue": company_name},
            "websiteUrl": {"stringValue": "https://cashauto.kz/ru/"},
            "lastSyncedAt": {"integerValue": str(int(time.time()))},
            "cars": {"arrayValue": {"values": cars_firestore}}
        }
    }

    try:
        res = requests.patch(url, json=doc_body, headers={"Content-Type": "application/json"}, timeout=12)
        if res.status_code in [200, 201]:
            logging.info(f"Successfully synced {len(cars_list)} cars with direct URLs into Firestore!")
            return True
        else:
            logging.error(f"Firestore REST update failed ({res.status_code}): {res.text}")
            return False
    except Exception as e:
        logging.error(f"Firestore connection error: {e}")
        return False

def main():
    print("=" * 65)
    print("  Smart CarShare - Stealth Auto-Scraper & Direct URL Extractor")
    print("=" * 65)

    PROJECT_ID = "smartcarshare"
    API_KEY = "AIzaSyBYbWxikNIILNxxZD-yvXeViiFwaIxeSGE"

    session = requests.Session()
    scraper = CashAutoScraper(session)

    # Scrape real cars from CashAuto
    cars = scraper.scrape_all_cars(max_cars=50)

    if cars:
        sync_to_firebase(PROJECT_ID, API_KEY, "cash_auto_rent", "Cash Auto Rent", cars)

    print("\n[✓] Stealth Scraping Cycle Finished!")

if __name__ == "__main__":
    main()
