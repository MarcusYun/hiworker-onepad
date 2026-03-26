# HiWorker OnePad — APK 빌드 가이드

## 🚀 APK 받는 방법 (GitHub Actions, 무료·5분)

### 1단계: GitHub 계정 만들기
👉 https://github.com/join (이미 있으면 로그인)

---

### 2단계: 새 저장소(Repository) 만들기
1. GitHub 로그인 후 우상단 **[+]** 클릭 → **"New repository"**
2. Repository name: `hiworker-onepad`
3. **Private** 선택 (코드 공개 안 하려면)
4. **"Create repository"** 클릭

---

### 3단계: 파일 올리기
1. 새 저장소 페이지에서 **"uploading an existing file"** 클릭
2. 이 ZIP 파일을 **압축 해제**한 뒤, 폴더 안의 **모든 파일/폴더**를 드래그해서 올리기
   > ⚠️ 폴더 자체가 아닌 **내용물**을 올려야 합니다
3. **"Commit changes"** 클릭

---

### 4단계: APK 자동 빌드 확인
1. 저장소 상단 탭 **"Actions"** 클릭
2. **"Build APK"** 워크플로우가 자동 실행 중
3. ✅ 초록 체크가 뜨면 완료 (약 5~8분 소요)

---

### 5단계: APK 다운로드
1. 완료된 워크플로우 클릭
2. 하단 **"Artifacts"** 섹션에서
3. **"HiWorker-OnePad-APK"** 클릭 → ZIP으로 다운로드
4. ZIP 압축 해제 → `app-debug.apk` 파일이 APK입니다

---

## 📲 패드에 APK 설치하기

### 설치 전 설정 (최초 1회)
1. 태블릿 **설정 → 보안 → 알 수 없는 출처 설치** 허용
   (또는 설정 → 앱 → 특별한 앱 접근 → 알 수 없는 앱 설치)

### 설치 방법
```
1. APK 파일을 태블릿으로 전송 (USB / 이메일 / 카카오톡)
2. 파일 관리자에서 app-debug.apk 탭
3. "설치" 탭
4. 홈 화면에 "HiWorker OnePad" 아이콘 생성
```

---

## 앱 기능

| 기능 | 설명 |
|------|------|
| 국기 탭 | 외국어 선택 (즉시 전환) |
| 왼쪽 버튼 탭 | 한국어 음성 녹음 시작 |
| 오른쪽 버튼 탭 | 외국어 음성 녹음 시작 |
| 자동 번역 | Google Translate (무료) |
| 음성 출력 | 기기 내장 TTS (오프라인) |
| 마이크 권한 | **최초 1회만** 물어봄 |
| 부팅 자동 실행 | 태블릿 켜면 자동 실행 |
| 전체화면 | 홈/뒤로 버튼 숨김 |

---

## 지원 언어
🇰🇷 한국어 · 🇺🇸 English · 🇨🇳 中文 · 🇯🇵 日本語 · 🇹🇭 ภาษาไทย
🇻🇳 Tiếng Việt · 🇮🇩 Indonesia · 🇲🇳 Монгол · 🇷🇺 Русский · 🇬🇧 English (UK)
