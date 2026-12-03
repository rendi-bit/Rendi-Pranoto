@echo off
title Auto Push ke GitHub - Admin Warung
cd /d "%~dp0"

echo ==================================================
echo        AUTO PUSH GITHUB - ADMIN WARUNG
echo ==================================================
echo.

git status -s
echo.

set "HAS_CHANGES="
for /f "delims=" %%i in ('git status --porcelain') do set "HAS_CHANGES=1"

if defined HAS_CHANGES (
    set /p msg="Masukkan pesan commit (tekan Enter untuk pesan otomatis): "
    if not defined msg (
        for /f "tokens=1-3 delims=/:. " %%a in ("%DATE% %TIME%") do (
            set "msg=Update project Admin Warung (%DATE%)"
        )
    )
    echo.
    echo [1/3] Menambahkan semua perubahan...
    git add -A
    if errorlevel 1 goto :error

    echo [2/3] Membuat commit...
    git commit -m "%msg%"
    if errorlevel 1 goto :error
) else (
    echo Tidak ada perubahan baru di lokal. Mengecek apakah ada commit yang belum di-push...
)

echo [3/3] Sinkronisasi dan Push ke GitHub (origin/main)...
git pull --rebase origin main
if errorlevel 1 goto :error

git push -u origin main
if errorlevel 1 goto :error

echo.
echo ==================================================
echo   BERHASIL! Semua perubahan sudah masuk ke GitHub.
echo ==================================================
pause
exit /b 0

:error
echo.
echo ==================================================
echo   GAGAL! Periksa pesan error di atas.
echo ==================================================
pause
exit /b 1
