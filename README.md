# iOS 27 Launcher (Liquid Glass) for Android

Android Launcher ที่ออกแบบ UX/UI ตามแนวทาง **iOS 27 — Liquid Glass** ของ iPhone เวอร์ชั่นล่าสุด

## ฟีเจอร์หลัก

1. **Liquid Glass Material (สไตล์ iOS 27)**
   - แผงกระจกโปร่งแสงไล่ระดับพร้อมขอบสะท้อนแสง (specular rim highlight) และพื้นหลังเบลอแบบเรียลไทม์ (`RenderEffect` บน Android 12+)
   - **แถบเลื่อนความใส Liquid Glass (Ultra Clear ↔ Default ↔ Fully Tinted)** ปรับได้ทั้งระบบเหมือน iOS 27
2. **ไอคอน Squircle และโหมดการปรับแต่งแบบ iOS**
   - ตัดขอบไอคอนแอปจริงในเครื่องเป็นทรง Squircle โค้งมนต่อเนื่องแบบ iOS
   - เลือกสไตล์ไอคอนได้ 4 แบบ: **ปกติ (Light)**, **มืด (Dark)**, **ใส (Clear / Glass)** และ **ย้อมสี (Tinted พร้อมชุดสีให้เลือก)**
   - เลือกขนาดไอคอน **ปกติ (มีชื่อแอป)** หรือ **ใหญ่ (ซ่อนชื่อแอป)**
3. **หน้าจอโฮม (Home Screen) & Jiggle Mode**
   - กริด 4 คอลัมน์ ปัดซ้าย-ขวาได้ลื่นไหล พร้อม Page Dots
   - โฟลเดอร์กระจก Liquid Glass แบบตารางย่อ 3×3 กดขยายเป็นหน้าต่างเบลอและ **แก้ชื่อโฟลเดอร์ได้**
   - กดค้างที่ไอคอนเพื่อเปิดเมนู (Context Menu): แก้ไขหน้าจอโฮม / เลื่อนซ้าย-ขวา / ข้อมูลแอป / นำออกจากหน้าจอ / ถอนการติดตั้ง
   - กดค้างที่พื้นที่ว่างเพื่อเข้า **Jiggle Mode** พร้อมปุ่ม **แก้ไข** และ **เสร็จสิ้น**
4. **Floating Liquid Glass Dock & Search Pill**
   - แคปซูล Dock ลอยด้านล่างรวม 4 แอปหลัก + ปุ่ม **ค้นหา** เหนือ Dock
5. **Today View (หน้าวิดเจ็ตด้านซ้ายสุด)**
   - วิดเจ็ตนาฬิกา (ดิจิทัล + เข็มอนาล็อก), วันที่ภาษาไทย, แบตเตอรี่วงแหวนแบบเรียลไทม์, การ์ดสภาพอากาศ, และสถานะ **Storage / RAM จริงของเครื่อง**
6. **App Library (คลังแอป — หน้าขวาสุด)**
   - จัดหมวดหมู่แอปที่ติดตั้งจริงในเครื่องอัตโนมัติ (โซเชียล, บันเทิง, เครื่องมือ, ทำงาน, สร้างสรรค์, ข้อมูล, ช้อปปิ้ง, เกม)
   - ช่องค้นหาสลับเป็นรายการแอปทั้งหมดแบบเรียลไทม์
7. **Spotlight Search**
   - ปัดลงจากกลาง/ซ้ายหน้าจอ หรือแตะปุ่ม **ค้นหา** เหนือ Dock
   - มีการ์ด **คำแนะนำโดย Siri** และค้นหาเว็บได้ทันที
8. **Control Center (ศูนย์ควบคุมสไตล์ iOS 26/27)**
   - ปัดลงจากมุมขวาบน หรือกดปุ่มควบคุมมุมขวาบน
   - ควบคุม **ความสว่างหน้าจอ**, **ระดับเสียง**, **ไฟฉายจริง (Torch)**, เปิดหน้าตั้งค่า Wi-Fi / Bluetooth / Airplane Mode, กล้อง, โฟกัส, ล็อกหมุนจอ และปุ่มสลับระดับความใส Liquid Glass
9. **Dynamic Island**
   - แคปซูลด้านบนแสดงเวลาและแบตเตอรี่ แตะเพื่อขยายเมนูลัด (เปิด/ปิดได้ในหน้าปรับแต่ง)
10. **วอลเปเปอร์ iOS 27 & วอลเปเปอร์เครื่อง**
    - มีวอลเปเปอร์โทน Aurora 6 แบบในตัว และรองรับการใช้วอลเปเปอร์จริงของ Android (`ของเครื่อง`)

## โครงสร้างโปรเจกต์

```text
ios-launcher/
├── settings.gradle.kts
├── build.gradle.kts
├── gradle.properties
└── app/
    ├── build.gradle.kts
    └── src/main/
        ├── AndroidManifest.xml
        ├── res/ (themes, strings, adaptive launcher icons)
        └── java/com/ioslauncher/liquidglass/
            ├── MainActivity.kt
            ├── model/LauncherModels.kt
            ├── data/
            │   ├── AppRepository.kt
            │   ├── PreferencesManager.kt
            │   └── SystemHelper.kt
            └── ui/
                ├── LauncherViewModel.kt
                ├── theme/LiquidGlass.kt
                └── components/
                    ├── AppIconComponents.kt
                    ├── HomeScreenAndWidgets.kt
                    ├── AppLibraryPage.kt
                    ├── OverlaysAndControlCenter.kt
                    └── CustomizeSheet.kt
```

## วิธี Build และติดตั้งบนเครื่อง Android

1. เปิดโฟลเดอร์ `ios-launcher` ด้วย **Android Studio** (หรือรันคำสั่ง `gradle assembleDebug` บนเครื่องที่เชื่อมต่ออินเทอร์เน็ตเพื่อดาวน์โหลด Android Gradle Plugin และ Jetpack Compose dependencies)
2. เมื่อ Build เสร็จจะได้ไฟล์ APK ที่:
   ```text
   app/build/outputs/apk/debug/app-debug.apk
   ```
3. ติดตั้งลงมือถือผ่านสาย USB ด้วยคำสั่ง:
   ```bash
   adb install -r app/build/outputs/apk/debug/app-debug.apk
   ```
   หรือคัดลอกไฟล์ `.apk` ไปกดติดตั้งบนเครื่องโดยตรง
4. เปิดแอป **iOS 27 Launcher** แล้วกด **แก้ไขหน้าจอโฮม → แก้ไข → ตั้งเป็น Launcher เริ่มต้นของเครื่อง**
