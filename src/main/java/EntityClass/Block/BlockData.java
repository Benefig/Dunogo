package EntityClass.Block;

import EntityClass.DestructibleObject.DestructibleObject;
import core.Placeable;
import core.Trap;
import javafx.scene.image.Image;


/**
 * Represents the data definition of a block in the game.
 *
 * <p>The {@code BlockData} class stores properties that describe how a block
 * behaves in the game world. These properties include collision settings,
 * durability, trap effects, damage modifiers, and placement rules.</p>
 *
 * <p>BlockData objects are typically registered through a block registry
 * and used by {@link DestructibleObject} instances placed in the world.</p>
 *
 * <h2>Block Properties</h2>
 * <ul>
 *   <li>Collision behavior</li>
 *   <li>Durability and destruction</li>
 *   <li>Trap effects</li>
 *   <li>Damage multipliers</li>
 *   <li>Placement validation rules</li>
 * </ul>
 *
 * @author
 * @version 1.0
 */
public class BlockData {
    /** Name of the block */
    public String name;

    /** Image used to render the block */
    public Image image;

    /** Determines whether the block has collision */
    public boolean hasCollision = true;

    /** Indicates if the block functions as a ladder */
    public boolean isLadder = false;

    /** Indicates if the block belongs to the wall rendering layer */
    public boolean isWallLayer = false;

    /** If true, the block cannot be destroyed by bombs */
    public boolean immuneToBomb = false;

    /** Damage multiplier when an entity touches the block */
    public int contactDamageMult = 1;

    /** Durability of the block before it breaks */
    public int durability = 10;

    /** Power value used for trap or combat mechanics */
    public int power = 0;

    /** Thorn damage applied when entities collide with the block */
    public int thorn = 0;

    /** Bomb radius or explosion modifier */
    public int bomra = 0;

    /** Placement validator used to check if the block can be placed */
    public Placeable validator;

    /** Trap behavior triggered when interacting with the block */
    public Trap trap;


    /**
     * Creates a new BlockData definition.
     *
     * @param name the name of the block
     * @param path path to the block texture image
     * @param vd placement validator used to check if the block
     *           can be placed in the world
     */
    public BlockData(String name, String path, Placeable vd) {
        this.name = name;
        validator=vd;
        try {
            this.image = new Image(getClass().getResourceAsStream(path));
        } catch (Exception e) {
            System.out.println("Error loading image for block: " + path);
        }
    }

    /**
     * Returns the name of the block.
     *
     * @return block name
     */
    public String getName() {
        return name;
    }
}