import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

import datamodel.Player;
import datamodel.enums.EntityStatusEffect;
import service.AbstractEntityService;
import service.DeadEntityException;

/**
 * Test class for the improved AbstractEntityService methods.
 */
public class AbstractEntityServiceTest {

    private Player testPlayer;

    @BeforeEach
    public void setUp() {
        testPlayer = new Player();
        testPlayer.setName("Test Player");
        testPlayer.setHealth(100);
        testPlayer.setStatusEffect(EntityStatusEffect.NORMAL);
        testPlayer.setStatusEffectDuration(0);
    }

    @Test
    public void testApplyStatusEffectWithDefaultDuration() throws DeadEntityException {
        // Test applying a burning effect (should have default duration of 3)
        AbstractEntityService.applyStatusEffect(testPlayer, EntityStatusEffect.BURNING);

        assertEquals(EntityStatusEffect.BURNING, testPlayer.getStatusEffect());
        assertEquals(3, testPlayer.getStatusEffectDuration());
    }

    @Test
    public void testApplyStatusEffectWithCustomDuration() throws DeadEntityException {
        // Test applying a custom duration
        AbstractEntityService.applyStatusEffect(testPlayer, EntityStatusEffect.BLESSED, 5);

        assertEquals(EntityStatusEffect.BLESSED, testPlayer.getStatusEffect());
        assertEquals(5, testPlayer.getStatusEffectDuration());
    }

    @Test
    public void testDecreaseStatusEffectDuration() throws DeadEntityException {
        // Setup: apply a status effect with duration 2
        AbstractEntityService.applyStatusEffect(testPlayer, EntityStatusEffect.FROZEN, 2);

        // First decrease
        AbstractEntityService.decreaseStatusEffectDuration(testPlayer);
        assertEquals(EntityStatusEffect.FROZEN, testPlayer.getStatusEffect());
        assertEquals(1, testPlayer.getStatusEffectDuration());

        // Second decrease - should reset to NORMAL
        AbstractEntityService.decreaseStatusEffectDuration(testPlayer);
        assertEquals(EntityStatusEffect.NORMAL, testPlayer.getStatusEffect());
        assertEquals(0, testPlayer.getStatusEffectDuration());
    }

    @Test
    public void testCanAct() throws DeadEntityException {
        // Test normal state - should be able to act
        assertTrue(AbstractEntityService.canAct(testPlayer));

        // Test frozen state - should not be able to act
        AbstractEntityService.applyStatusEffect(testPlayer, EntityStatusEffect.FROZEN);
        assertFalse(AbstractEntityService.canAct(testPlayer));

        // Test stunned state - should not be able to act
        AbstractEntityService.applyStatusEffect(testPlayer, EntityStatusEffect.STUNNED);
        assertFalse(AbstractEntityService.canAct(testPlayer));

        // Test other status effects - should be able to act
        AbstractEntityService.applyStatusEffect(testPlayer, EntityStatusEffect.BURNING);
        assertTrue(AbstractEntityService.canAct(testPlayer));

        AbstractEntityService.applyStatusEffect(testPlayer, EntityStatusEffect.BLESSED);
        assertTrue(AbstractEntityService.canAct(testPlayer));
    }

    @Test
    public void testDeadEntityCannotAct() {
        // Kill the player
        AbstractEntityService.kill(testPlayer);

        // Should throw exception when trying to check if dead entity can act
        assertThrows(DeadEntityException.class, () -> {
            AbstractEntityService.canAct(testPlayer);
        });
    }

    @Test
    public void testDeadEntityCannotHaveStatusEffect() {
        // Kill the player
        AbstractEntityService.kill(testPlayer);

        // Should throw exception when trying to apply status effect to dead entity
        assertThrows(DeadEntityException.class, () -> {
            AbstractEntityService.applyStatusEffect(testPlayer, EntityStatusEffect.BURNING);
        });
    }
}
