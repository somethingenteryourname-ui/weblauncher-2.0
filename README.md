# WebLauncher

A Paper 1.21.11 plugin that adds a special White Dye called **Web Launcher**.
Right-click to throw an egg — if it hits another player, a 3x3x3 cage of
cobwebs traps them for 3 seconds, then vanishes automatically. 5-second
cooldown per player. End Crystal explosions can't destroy the webs early.

This README has two parts:
1. **Get the .jar using GitHub** (no coding needed)
2. **How to use the plugin in-game**

---

## Part 1: Get the .jar using GitHub

You don't need to know Java, Gradle, or GitHub Actions. Just follow these
steps exactly.

### Step 1 — Create a GitHub account (skip if you have one)
Go to https://github.com and sign up. It's free.

### Step 2 — Create a new repository
1. Click the **+** icon (top right) → **New repository**.
2. Name it anything, e.g. `weblauncher-plugin`.
3. Leave everything else default.
4. Click **Create repository**.

### Step 3 — Upload these files
1. On your new (empty) repository page, click **uploading an existing file**
   (or **Add file → Upload files**).
2. Drag in **the entire contents of this project folder** — all the files
   and folders exactly as they are, keeping the same folder structure
   (`src/`, `.github/`, `build.gradle`, `settings.gradle`, etc.).
   - GitHub's uploader supports dragging whole folders in most browsers.
     If it doesn't accept folders directly, upload the zip you were given
     and then use GitHub's "Add file" to unzip it into the repo, **or**
     use GitHub Desktop (https://desktop.github.com) which makes dragging
     a whole folder into a repo simple.
3. Scroll down and click **Commit changes**.

### Step 4 — Let GitHub build the plugin
1. Click the **Actions** tab at the top of your repository.
2. You should see a workflow called **Build Plugin**. Click it.
3. If it hasn't started automatically, click **Run workflow** → **Run
   workflow** (green button).
4. Wait 1–3 minutes for it to finish. A green checkmark means success.

### Step 5 — Download the .jar
1. Still on the finished workflow run's page, scroll down to
   **Artifacts**.
2. Click **WebLauncher-plugin** to download it — it's a zip file
   containing your compiled `WebLauncher-1.0.0.jar`.
3. Unzip it on your computer to get the `.jar` file.

### Step 6 — Upload the .jar to Minehut
1. Log in to Minehut and open your server's dashboard.
2. Go to the **Plugins** section.
3. Upload the `.jar` file you just downloaded.
4. **Restart your server** (plugins only load on startup/restart).

That's it — the plugin is installed.

---

## Part 2: How to use the plugin in-game

### Get the special item
Type in chat:

```
/webitem
```

This gives you one **Web Launcher** White Dye (it looks like normal White
Dye but has a special name and description).

### Use the ability
Right-click (in air or at a block) while holding the Web Launcher. It
throws an egg, just like a normal thrown egg.

- If that egg hits another player, a 3x3x3 cage of cobwebs (3 blocks wide,
  3 blocks tall) appears around them, trapping/slowing them.
- The cobwebs disappear automatically after **3 seconds**.
- Your **5-second cooldown** starts the moment you throw the egg, whether
  or not it hits someone. If you try to throw again while on cooldown,
  nothing is thrown and you'll see: `Ability is on cooldown!`
- The special egg never hatches into a chicken.
- Normal White Dye (without the special name/tag) behaves completely
  normally — it's only this specific item that has the ability.

### Notes on how it behaves
- The plugin only ever places cobwebs on empty (air) blocks, and only ever
  removes the exact cobwebs it placed — it won't touch pre-existing blocks
  or webs.
- Multiple players can use the ability at the same time; each trap and each
  player's cooldown are tracked completely independently.
- End Crystal explosions cannot destroy these temporary cobwebs early; the
  webs simply wait out their 3 seconds no matter what.

### Permission
The command and ability both use a single permission node:

```
weblauncher.use
```

By default, **every player** has this permission (`default: true` in
`plugin.yml`), so it works out of the box on Minehut with no extra setup.
If you ever want to restrict who can use it, use a permissions plugin
(e.g. LuckPerms) to set `weblauncher.use` to `false` for the default group
and grant it only to specific players/groups.

---

## Project structure (for reference)

```
WebLauncher/
├── build.gradle                 Gradle build configuration + Paper API dependency
├── settings.gradle              Gradle project name
├── src/main/java/com/weblauncher/
│   ├── WebLauncherPlugin.java   Main plugin class
│   ├── AbilityListener.java     Detects the right-click, handles cooldown + web trap
│   ├── ExplosionGuardListener.java  Protects webs from End Crystal explosions
│   ├── WebItemCommand.java      /webitem command
│   └── BlockKey.java            Tracks exactly which blocks the plugin placed
├── src/main/resources/
│   └── plugin.yml               Plugin metadata, command, and permission
└── .github/workflows/
    └── build.yml                GitHub Actions workflow that compiles the plugin
```
