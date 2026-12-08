package com.lying.pvz.client.render.renderer.entity.plant.fire;

import com.lying.pvz.client.model.entity.plant.fire.TorchWoodModel;
import com.lying.pvz.client.render.renderer.entity.plant.PvZPlantRender;
import com.lying.pvz.client.render.state.entity.plant.PvZPlantRenderState;
import com.lying.pvz.common.level.entity.plant.fire.TorchWoodEntity;
import com.lying.pvz.utils.StringUtil;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

public class TorchWoodRender extends PvZPlantRender<TorchWoodEntity, TorchWoodModel> {

	private static final String BLUE_TEXTURE = "textures/entity/plant/flame/torch_wood_blue.png";

	public TorchWoodRender(EntityRendererProvider.Context ctx) {
		super(ctx, new TorchWoodModel(ctx.bakeLayer(TorchWoodModel.LAYER_LOCATION)), 0.4f);
	}

	@Override
	public void extractRenderState(TorchWoodEntity entity, PvZPlantRenderState state, float partialTick) {
		super.extractRenderState(entity, state, partialTick);
		if (entity.getFlameType() == TorchWoodEntity.FlameTypes.BLUE) {
			state.texture = StringUtil.id(BLUE_TEXTURE);
		}
	}

}