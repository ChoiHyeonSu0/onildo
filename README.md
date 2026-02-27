# 📝 오닐도 (Onildo)
> **"오늘도, 내일도. 당신의 성장을 기록하고 AI로 분석하세요."**

**오닐도**는 매일의 학습 기록(TIL: Today I Learned)을 관리하고, AI 분석을 통해 학습의 질을 높여주는 안드로이드 애플리케이션입니다. 단순히 적는 것에 그치지 않고, AI가 당신의 어려움을 파악하고 성장을 시각화해 줍니다.

---

## ✨ 주요 기능

* **TIL 기록 및 관리**: 오늘 배운 내용, 어려웠던 점, 내일의 할 일을 간편하게 CRUD(생성, 조회, 수정, 삭제)합니다.
* **AI 학습 분석**: OpenAI API를 활용하여 작성된 기록을 분석하고, 학습자에게 필요한 인사이트와 피드백을 제공합니다.
* **학습 데이터 시각화**: `Vico`를 사용하여 학습량과 트렌드를 차트로 한눈에 확인합니다.
* **월간 회고**: 한 달간의 기록을 모아보며 자신의 성장 궤적을 복기할 수 있습니다.

---

## 🛠 Tech Stack

| 분류 | 기술 스택 |
| :--- | :--- |
| **Language** | Kotlin |
| **UI Framework** | Jetpack Compose |
| **Architecture** | MVVM Pattern with Hilt (DI) |
| **Local DB** | Room Database |
| **Network** | Retrofit2, OkHttp |
| **AI** | OpenAI API (GPT) |
| **Chart** | Vico |
| **Widget** | Glance |
| **Tooling** | Android Studio, Git, Figma |

---

## 📂 Project Structure

```text
app/
├── data/          # Room DB, DAO, Local/Remote Repository Implementation, API Interfaces
├── model/         # Models
├── ui/            # Compose Screens, ViewModels, Components, Theme, widget
├── di/            # Hilt Modules
└── util/          # Constants, Extensions, Exit Handler
```

---
## 💡 기대 효과
* **동기 부여**: 최소한의 입력으로 성취감을 체감하며 학습 동력을 유지합니다.

* **질적 향상**: 기록을 데이터화하고 시각화함으로써 배움의 깊이를 더합니다.

* **효율성 극대화**: AI가 분석을 대신 수행하여 학습자는 '공부'에만 집중할 수 있는 시간을 확보합니다.
