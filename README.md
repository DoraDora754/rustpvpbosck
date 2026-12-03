# Rust Arsenal (Forge 1.12.2)

Guns (AK, Thompson, MP5, bolt), metal armor set, recoil, ADS, ALT free-look.

Keys: LMB fire | RMB aim | R reload | ALT free look

## Build on GitHub
1. Create an empty repo, then in this folder:
   ```
   git init && git add . && git commit -m "init"
   git branch -M main
   git remote add origin https://github.com/<you>/<repo>.git
   git push -u origin main
   ```
2. Actions tab -> `build` runs on every push. Jar: run page -> Artifacts -> `rustarsenal-jar`.
3. Release: `git tag v1.0.0 && git push origin v1.0.0` -> jar is attached to Releases.

## Local build
JDK 8 + Gradle 4.10.3: `gradle setupDecompWorkspace build` (or `gradle runClient` to test).

## Assets
Everything in `src/main/resources/assets/rustmod/` is placeholder art made by `gen_textures.py`.
Replace PNGs/models/sounds with your own originals. Do not commit game-ripped assets to a public repo.
