# Optional Cactus / Needle 3 Assets

Do not commit model weights or native binaries unless your distribution/license plan permits it.

The upstream Cactus project currently documents Android native targets for its engine and Needle 3 as an on-device tool-calling model.

Expected optional layout:

```text
third_party/cactus/android/
  include/cactus.h
  lib/arm64-v8a/libcactus.a
  needle3.cact
```

The source tree intentionally remains buildable without these assets; the app reports Needle 3 as unavailable until the runtime is actually loaded.
