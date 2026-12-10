### UC-1: Select Difficulty & Start Battle
- **Actor:** Player
- **Goal:** Start a match at Easy, Medium, or Hard difficulty.
- **Main Flow:**
    1. Application prompts the player to choose Easy, Medium, or Hard.
    2. Player enters a valid choice.
    3. System loads encounter data, builds the party and enemy via the difficulty factory, and starts round 1.
- **Alternative / Invalid Flow:**
    - Player enters a non-number or out-of-range input: system prints an error message and re-prompts without crashing.

### UC-2: Plan & Execute a Combat Round
- **Actor:** Player
- **Goal:** View turn order, queue party actions, and resolve a round.
- **Main Flow:**
    1. System rolls initiative (with tie-breaking) and displays the move order.
    2. Player chooses an action (attack/cast, item, or defend) and target for each living party member.
    3. Enemy AI chooses actions, and the system executes queued commands in turn order.
- **Alternative / Invalid Flow:**
    - Invalid menu input: system re-prompts for a valid action/target.
    - Boss uses a debuff: buff stacks on affected targets are cleared.