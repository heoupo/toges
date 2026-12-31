package com.woupeolih.toges.client.model;

import com.woupeolih.toges.Toges;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.resources.Identifier;

/**
 * 26.4.1: 原生比例的幼年历战武装烂恶意模型。
 * <p>
 * 历战武装烂恶意与武装烂恶意共用同一份成年几何/动画，幼体也共用 {@code baby_armor_spite.bbmodel}
 * 的 64x64 原生幼体几何（见 {@link BabyArmoredSpiteModel#createBodyLayer()}），仅绑定层与贴图不同：
 * {@code tempered/tempered_armored_spite_baby.png}。
 * 继承 {@link TemperedArmoredSpiteModel} 以复用历战版全套动画；不再做 PoseStack / root / head 缩放。
 */
public class TemperedBabyArmoredSpiteModel<S extends TogesHumanoidRenderState> extends TemperedArmoredSpiteModel<S> {
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath(Toges.MODID, "tempered_baby_armored_spite"), "main");

	public TemperedBabyArmoredSpiteModel(ModelPart root) {
		super(root);
	}

	/** 与 {@link BabyArmoredSpiteModel} 一致：附加头颅层随 0.75 倍幼体头部缩放。 */
	@Override
	public float getCustomHeadLayerScale() {
		return 0.75F;
	}

	public static LayerDefinition createBodyLayer() {
		return BabyArmoredSpiteModel.createBodyLayer();
	}
}
