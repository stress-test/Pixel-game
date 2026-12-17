# Celeste Mobile

Bản platformer pixel-art độc lập cho Android, lấy cảm hứng từ cơ chế của Celeste Classic.

## Tính năng
- Chạy, nhảy hai lần, dash và hồi dash khi tiếp đất.
- Chướng ngại gai, nền tảng, checkpoint và cờ đích.
- Điều khiển cảm ứng, màn hình ngang và giao diện tiếng Việt.
- Đếm số lần tử vong.
- GitHub Actions tự động build APK khi push lên main.

## Lấy APK
1. Mở tab Actions.
2. Chọn workflow Build Celeste Mobile APK.
3. Mở lần chạy mới nhất và tải artifact Celeste-Mobile-APK.
4. Giải nén ZIP để lấy app-debug.apk.

Cần JDK 17 và Gradle 8.9 để build local bằng lệnh: gradle assembleDebug.

Đây là bản chuyển thể độc lập, không bao gồm tài nguyên gốc của cartridge PICO-8.
