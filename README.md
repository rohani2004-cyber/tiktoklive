# TikTok Live Gift (Minecraft 1.21.1 NeoForge)

## Build
1. Pasang JDK 21.
2. Buka folder ini di IntelliJ IDEA, set Gradle 8.10.2, lalu jalankan task `build`.
   (Atau unggah isi folder ke repo GitHub: tab Actions akan membuat jar-nya.)
3. Salin jar dari `build/libs` ke folder `mods`.

## Pakai
1. Pasang TikFinity Desktop, hubungkan ke username TikTok kamu, mulai live.
2. Di Minecraft (cheat harus aktif): `/tiktok connect`
3. Tes tanpa live: `/tiktok test 3 rose`

Perintah lain: `/tiktok disconnect`, `/tiktok reload`.

## Atur gift
Edit `config/tiktoklive.json` (dibuat saat pertama connect/test), lalu `/tiktok reload`.
Nama gift harus sama dengan nama di TikTok. Placeholder: {user} {nickname} {gift} {count}.
Perintah dijalankan di posisi pemain; @s = kamu.
