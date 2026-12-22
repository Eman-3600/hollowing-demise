package net.eman3600.hdemise.entity.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.*;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.entity.model.EntityModelPartNames;

@Environment(EnvType.CLIENT)
public class FlyingSpiritEntityModel extends Model<Object> {
    protected final ModelPart body;
    protected final ModelPart tail;

    public FlyingSpiritEntityModel(ModelPart root) {
        super(root, RenderLayers::entityTranslucent);
        this.body = root.getChild(EntityModelPartNames.BODY);
        this.tail = root.getChild(EntityModelPartNames.TAIL);
    }
}
