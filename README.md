# local-llm

Kotlin CLI приложение для чата с Ollama с поддержкой голосового ввода через Whisper.

## Возможности

- Чат с локальными LLM моделями через Ollama
- Голосовой ввод с транскрибацией через Whisper.cpp
- Streaming ответов
- История диалогов
- Загрузка статистики сервера

## Требования

- Java 17 или выше
- [Ollama](https://ollama.ai/) сервер
- (Опционально) Модель Whisper для голосового ввода

## Настройка

This project uses [Gradle](https://gradle.org/).
To build and run the application, use the *Gradle* tool window by clicking the Gradle icon in the right-hand toolbar,
or run it directly from the terminal:

* Run `./gradlew run` to build and run the application.
* Run `./gradlew build` to only build the application.
* Run `./gradlew check` to run all checks, including tests.
* Run `./gradlew clean` to clean all build outputs.

Note the usage of the Gradle Wrapper (`./gradlew`).
This is the suggested way to use Gradle in production projects.

[Learn more about the Gradle Wrapper](https://docs.gradle.org/current/userguide/gradle_wrapper.html).

[Learn more about Gradle tasks](https://docs.gradle.org/current/userguide/command_line_interface.html#common_tasks).

## Настройка голосового ввода (опционально)

Для использования голосового ввода необходимо скачать модель Whisper:

```bash
mkdir -p models
curl -L https://huggingface.co/ggerganov/whisper.cpp/resolve/main/ggml-base.bin -o models/ggml-base.bin
```

**Размер модели**: ~150MB (ggml-base.bin)

**Альтернативные модели**:
- `ggml-tiny.bin` (~75MB) - быстрее, менее точная
- `ggml-small.bin` (~500MB) - точнее, медленнее

## Запуск

### С моделью Whisper по умолчанию (models/ggml-base.bin)

```bash
./gradlew run --args="http://localhost:11434"
```

### С кастомным путем к модели Whisper

```bash
./gradlew run --args="http://localhost:11434 /path/to/whisper-model.bin"
```

### Без голосового ввода

Если модель Whisper не найдена, приложение запустится с предупреждением и голосовой ввод будет недоступен.

## Использование

В интерактивном режиме доступны следующие команды:

- **Обычный ввод**: введите ваш запрос и нажмите Enter
- **voice**: записать голосовое сообщение (10 секунд)
- **load-stats**: загрузить статистику Ollama сервера
- **exit**: выход из приложения

## Архитектура проекта

This project follows the suggested multi-module setup and consists of the `app` and `utils` subprojects.
The shared build logic was extracted to a convention plugin located in `buildSrc`.

This project uses a version catalog (see `gradle/libs.versions.toml`) to declare and version dependencies
and both a build cache and a configuration cache (see `gradle.properties`).

### Компоненты голосового ввода

- **AudioRecorder**: запись аудио с микрофона (javax.sound.sampled)
- **WhisperTranscriber**: транскрибация аудио в текст (whisper-jni)
- **VoiceInputHandler**: координация процесса голосового ввода