package enemy_brain;

public class EnemyAI {
    // Define the local state machine for the Boss
    public enum AIState {
        CHASING,    // Too far, running towards player
        ATTACKING,  // Close enough, throwing punches/slashes
        RETREATING  // Low health or tactical repositioning
    }

    private AIState currentState = AIState.CHASING;
    private int attackCooldown = 0;

    /**
     * Updates the local AI logic every frame based on pure mathematics.
     * @param enemyX Current X of the enemy
     * @param enemyY Current Y of the enemy
     * @param playerX Current X of the player
     * @param playerY Current Y of the player
     * @return An array containing [moveX, moveY, shouldAttack] (1 = positive, -1 = negative, 0 = idle)
     */
    public int[] decideAction(int enemyX, int enemyY, int playerX, int playerY)
    {
        int[] action = new int[3]; // [0]=moveX, [1]=moveY, [2]=attack (0 or 1)

        // Calculate the absolute distance between Enemy and Player
        double distance = Math.sqrt(Math.pow(playerX - enemyX, 2) + Math.pow(playerY - enemyY, 2));

        // 1. State Switching Logic
        if (distance > 60)
        {
            currentState = AIState.CHASING;
        }
        else
        {
            currentState = AIState.ATTACKING;
        }

        // 2. Execute Action based on State (No internet needed!)
        if (currentState == AIState.CHASING)
        {
            // Determine X direction
            if (enemyX < playerX)
            {
                action[0] = 1;
            }
            else if (enemyX > playerX)
            {
                action[0] = -1;
            }

            // Determine Y direction
            if (enemyY < playerY)
            {
                action[1] = 1;
            }
            else if (enemyY > playerY)
            {
                action[1] = -1;
            }

            action[2] = 0; // Do not attack while chasing
        }
        else if (currentState == AIState.ATTACKING)
        {
            action[0] = 0; // Stop moving to execute attack animation
            action[1] = 0;

            if (attackCooldown <= 0)
            {
                action[2] = 1; // TRIGGER ATTACK!
                attackCooldown = 30; // Cooldown timer (approx 0.5 seconds at 60 FPS)
            }
            else
            {
                action[2] = 0;
                attackCooldown--;
            }
        }

        return action;
    }
}