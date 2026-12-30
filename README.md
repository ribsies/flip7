# Flip 7 Score Card

A small Blazor WebAssembly app (.NET 10 + MudBlazor) for keeping score in Flip 7.

- Add players. Their totals are ranked with the highest score at the top; round history keeps the order you added them.
- The faint **To win** column shows how many points each player still needs to reach the target.
- Type each player's points for the round in their scoreboard row and tap **Add round** at the top; totals update right away.
- Edit or delete any past round.
- Anyone at or above the target (200 by default, changeable) is highlighted with a trophy.
- The game is saved in your browser, so a refresh doesn't lose it. **New game** clears scores (and optionally players).

## Run it

Requires the .NET 10 SDK (https://dotnet.microsoft.com/download).

```
dotnet run
```

Then open the URL it prints (http://localhost:5xxx).

To play on your phone on the same Wi-Fi:

```
dotnet run --urls http://0.0.0.0:5000
```

and browse to `http://<your-computer's-IP>:5000`.

## Android app

See [android/README.md](android/README.md).

## iPhone Home Screen app

Open the published site in Safari, tap Share, then **Add to Home Screen**. It gets its own icon, opens full screen,
and works offline after the first time it has loaded. The Home Screen app keeps its own saved game,
separate from the one in Safari.

An update downloads in the background the next time the app is opened with a connection,
and shows after the app is fully closed (swiped away) and opened again.

## Publishing

Every push to `main` builds the app and publishes it to GitHub Pages (`.github/workflows/pages.yml`).
This needs **Settings > Pages > Source** set to **GitHub Actions** once.

To host it elsewhere:

```
dotnet publish -c Release
```

Upload the contents of `bin/Release/net10.0/publish/wwwroot` to any static host. It works in a subfolder too.
Offline use and the Home Screen app need HTTPS. Upload the files unchanged: the offline copy is checked against their hashes.

## Fonts

`wwwroot/fonts` holds Jost and Alfa Slab One (SIL Open Font License).
