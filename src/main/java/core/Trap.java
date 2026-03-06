package core;

import EntityClass.DestructibleObject.DestructibleObject;
import EntityClass.Entity;

public interface Trap {
    void intersac(GamePanel gp, Entity att, DestructibleObject obj);
}
