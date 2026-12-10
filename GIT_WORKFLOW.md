# NEXOS Git workflow

## First push

```bash
git init
git branch -M main
git add .
git commit -m "Initialize NEXOS native Android app"
git remote add origin <YOUR_GITHUB_REPOSITORY_URL>
git push -u origin main
```

## Feature changes

```bash
git checkout -b feature/<name>
# edit / test
git add .
git commit -m "Describe the NEXOS change"
git push -u origin feature/<name>
```

## Continuous integration

`.github/workflows/android.yml` builds the debug APK and unit tests on pushes and pull requests to `main`.

Do not commit release keystores, model weights, native proprietary binaries, or API secrets.
