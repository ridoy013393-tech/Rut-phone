# RootGuru — Android Rooting A–Z Guide & Live Device Inspector

একটি বাংলা-ভিত্তিক Android রুট গাইড, লাইভ ডিভাইস ডায়াগনস্টিক চেকার, ব্র্যান্ড-ভিত্তিক বুটলোডার আনলক নির্দেশিকা এবং ADB/Fastboot কমান্ড ভল্ট অ্যাপ।

> **গুরুত্বপূর্ণ নোট:** আধুনিক Android ফোনের নিরাপত্তার কারণে কোনো সাধারণ অ্যাপ একা নিজেই ফোনকে ১০০% অটোমেটিক রুট করতে পারে না। এই অ্যাপটি কোনো ভুয়া "১-ক্লিক রুট" দাবি করে না — বরং আসল ডিভাইস তথ্য পরীক্ষা ও নিরাপদ A–Z নির্দেশিকা দেয়।

---

## GitHub Actions দিয়ে APK বিল্ড ও ফোনে ইনস্টল করার নিয়ম

এই প্রজেক্টে `.github/workflows/build-apk.yml` যুক্ত করা আছে, যা GitHub-এ পুশ করার সাথে সাথে অটোমেটিক APK বিল্ড করবে।

1. এই প্রজেক্টটি আপনার GitHub রিপোজিটরিতে পুশ/আপলোড করুন (`main` বা `master` ব্রাঞ্চে)।
2. GitHub-এ আপনার রিপোজিটরির **Actions** ট্যাবে যান।
3. **Build Android APK** ওয়ার্কফ্লো চালু হবে (অথবা বাম পাশ থেকে এটি সিলেক্ট করে **Run workflow** চাপুন)।
4. বিল্ড শেষ হলে (সবুজ টিক চিহ্ন ✅ আসলে) রানটির ভেতরে ঢুকে **Artifacts** সেকশন থেকে **`RootGuru-debug-apk`** ডাউনলোড করুন।
5. ডাউনলোড করা `.zip` ফাইলটি Extract/Unzip করে **`app-debug.apk`** বের করুন এবং মোবাইলে ট্যাপ করে ইনস্টল করুন। *(প্রথমবার ইনস্টলের সময় ফোনে "Install unknown apps" অনুমতি চাইতে পারে।)*

---

## লোকালি (কম্পিউটারে) APK বিল্ড করার নিয়ম

```bash
# debug.keystore না থাকলে তৈরি করে নিন
base64 --decode debug.keystore.base64 > debug.keystore

# APK বিল্ড করুন
chmod +x gradlew
./gradlew :app:assembleDebug
```

বিল্ড শেষে APK পাওয়া যাবে: `app/build/outputs/apk/debug/app-debug.apk`
