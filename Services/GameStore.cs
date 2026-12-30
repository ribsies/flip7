using System.Text.Json;
using Flip7ScoreCard.Models;
using Microsoft.JSInterop;

namespace Flip7ScoreCard.Services;

/// <summary>Saves the current game to the browser's localStorage so a refresh doesn't lose it.</summary>
public class GameStore(IJSRuntime js)
{
    private const string Key = "flip7-scorecard-game";

    public async Task<GameState> LoadAsync()
    {
        try
        {
            var json = await js.InvokeAsync<string?>("localStorage.getItem", Key);
            if (!string.IsNullOrWhiteSpace(json))
                return JsonSerializer.Deserialize<GameState>(json) ?? new GameState();
        }
        catch
        {
            // Storage unavailable or data corrupt: start fresh.
        }
        return new GameState();
    }

    public async Task SaveAsync(GameState state)
    {
        try
        {
            await js.InvokeVoidAsync("localStorage.setItem", Key, JsonSerializer.Serialize(state));
        }
        catch
        {
            // Ignore (e.g. private browsing with storage blocked).
        }
    }
}
