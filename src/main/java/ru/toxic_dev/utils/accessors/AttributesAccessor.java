package ru.toxic_dev.utils.accessors;

import ru.toxic_dev.ttrpg.abilities.Ability;
import ru.toxic_dev.ttrpg.attributes.AttributesContainer;

import java.util.ArrayList;

public interface AttributesAccessor {
    AttributesContainer frs$getAttributes();
    void frs$setAttributes(AttributesContainer attributes);
    ArrayList<Ability> frs$getAbilities();
    void frs$setAbilities(ArrayList<Ability> abilities);
    void frs$addAbility(Ability ability);
}
