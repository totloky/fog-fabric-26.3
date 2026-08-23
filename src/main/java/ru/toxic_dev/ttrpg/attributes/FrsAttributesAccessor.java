package ru.toxic_dev.ttrpg.attributes;

import ru.toxic_dev.ttrpg.abilities.Ability;

import java.util.ArrayList;

public interface FrsAttributesAccessor {
    FrsAttributesContainer frs$getAttributes();
    void frs$setAttributes(FrsAttributesContainer attributes);
    ArrayList<Ability> frs$getAbilities();
    void frs$setAbilities(ArrayList<Ability> abilities);
    void frs$addAbility(Ability ability);
}
