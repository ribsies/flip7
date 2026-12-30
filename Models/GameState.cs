namespace Flip7ScoreCard.Models;

public class Player
{
    public Guid Id { get; set; } = Guid.NewGuid();
    public string Name { get; set; } = "";
}

public class Round
{
    // Player id -> points scored that round. Missing player = 0.
    public Dictionary<Guid, int> Scores { get; set; } = new();
}

public record Standing(Player Player, int Total, int Place);

public class GameState
{
    public const int DefaultTarget = 200;

    // Order of this list is the order players were added (used for round history).
    // The scoreboard uses Standings() for the score order.
    public List<Player> Players { get; set; } = new();
    public List<Round> Rounds { get; set; } = new();
    public int TargetScore { get; set; } = DefaultTarget;

    public int ScoreFor(Round round, Player player) =>
        round.Scores.TryGetValue(player.Id, out var s) ? s : 0;

    public int TotalFor(Player player) => Rounds.Sum(r => ScoreFor(r, player));

    /// <summary>Points still needed to reach the target; 0 once it is reached.</summary>
    public int PointsNeeded(Player player) => Math.Max(0, TargetScore - TotalFor(player));

    /// <summary>Players by total, highest first. Tied players share a place and keep the order they were added.</summary>
    public List<Standing> Standings()
    {
        var totals = Players.Select(p => (Player: p, Total: TotalFor(p))).ToList();
        return totals
            .OrderByDescending(x => x.Total)
            .Select(x => new Standing(x.Player, x.Total, 1 + totals.Count(o => o.Total > x.Total)))
            .ToList();
    }

    public bool HasReachedTarget(Player player) => TotalFor(player) >= TargetScore;
}
