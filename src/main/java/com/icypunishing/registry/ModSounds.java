package com.icypunishing.registry;

import com.icypunishing.IcyPunishing;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.Map;

public final class ModSounds {

    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(net.minecraft.core.registries.Registries.SOUND_EVENT, IcyPunishing.MODID);

    public static final DeferredHolder<SoundEvent, SoundEvent> HY_ACT_FLASH1 = reg("hy_act_flash1");
    public static final DeferredHolder<SoundEvent, SoundEvent> HY_ACT_FLASH2 = reg("hy_act_flash2");
    public static final DeferredHolder<SoundEvent, SoundEvent> HY_NML_1 = reg("hy_nml_1");
    public static final DeferredHolder<SoundEvent, SoundEvent> HY_NML_2 = reg("hy_nml_2");
    public static final DeferredHolder<SoundEvent, SoundEvent> HY_NML_3 = reg("hy_nml_3");
    public static final DeferredHolder<SoundEvent, SoundEvent> HY_NML_4 = reg("hy_nml_4");
    public static final DeferredHolder<SoundEvent, SoundEvent> HY_NML_5 = reg("hy_nml_5");
    public static final DeferredHolder<SoundEvent, SoundEvent> HY_NML_6 = reg("hy_nml_6");
    public static final DeferredHolder<SoundEvent, SoundEvent> HY_ATK41 = reg("hy_atk41");
    public static final DeferredHolder<SoundEvent, SoundEvent> HY_ATK42 = reg("hy_atk42");
    public static final DeferredHolder<SoundEvent, SoundEvent> HY_ATK43 = reg("hy_atk43");
    public static final DeferredHolder<SoundEvent, SoundEvent> HY_ATK44 = reg("hy_atk44");
    public static final DeferredHolder<SoundEvent, SoundEvent> HY_DANDAO41 = reg("hy_dandao41");
    public static final DeferredHolder<SoundEvent, SoundEvent> HY_DANDAO42 = reg("hy_dandao42");
    public static final DeferredHolder<SoundEvent, SoundEvent> HY_DANDAO43 = reg("hy_dandao43");
    public static final DeferredHolder<SoundEvent, SoundEvent> HY_DANDAO44 = reg("hy_dandao44");
    public static final DeferredHolder<SoundEvent, SoundEvent> HY_SKILL_11 = reg("hy_skill_11");
    public static final DeferredHolder<SoundEvent, SoundEvent> HY_SKILL_13 = reg("hy_skill_13");
    public static final DeferredHolder<SoundEvent, SoundEvent> HY_SKILL_13ZHA = reg("hy_skill_13zha");
    public static final DeferredHolder<SoundEvent, SoundEvent> HY_SKILL_21 = reg("hy_skill_21");
    public static final DeferredHolder<SoundEvent, SoundEvent> HY_SKILL_31 = reg("hy_skill_31");
    public static final DeferredHolder<SoundEvent, SoundEvent> HY_SKILL_33 = reg("hy_skill_33");
    public static final DeferredHolder<SoundEvent, SoundEvent> HY_BUFF01 = reg("hy_buff01");
    public static final DeferredHolder<SoundEvent, SoundEvent> HY_EX_1 = reg("hy_ex_1");
    public static final DeferredHolder<SoundEvent, SoundEvent> HY_EX_2 = reg("hy_ex_2");
    public static final DeferredHolder<SoundEvent, SoundEvent> HY_EX_3 = reg("hy_ex_3");
    public static final DeferredHolder<SoundEvent, SoundEvent> HY_EX_NATO = reg("hy_ex_nato");
    public static final DeferredHolder<SoundEvent, SoundEvent> HY_ULT = reg("hy_ult");
    public static final DeferredHolder<SoundEvent, SoundEvent> HY_ULT_BUFF = reg("hy_ult_buff");
    public static final DeferredHolder<SoundEvent, SoundEvent> HY_ULT_WEAPON = reg("hy_ult_weapon");
    public static final DeferredHolder<SoundEvent, SoundEvent> HY_ULT_HIT1 = reg("hy_ult_hit1");
    public static final DeferredHolder<SoundEvent, SoundEvent> HY_ULT_HIT2 = reg("hy_ult_hit2");
    public static final DeferredHolder<SoundEvent, SoundEvent> HY_IMP_1 = reg("hy_imp_1");
    public static final DeferredHolder<SoundEvent, SoundEvent> HY_IMP_2A = reg("hy_imp_2a");
    public static final DeferredHolder<SoundEvent, SoundEvent> HY_IMP_2B = reg("hy_imp_2b");
    public static final DeferredHolder<SoundEvent, SoundEvent> HY_IMP_3A = reg("hy_imp_3a");
    public static final DeferredHolder<SoundEvent, SoundEvent> HY_IMP_3B = reg("hy_imp_3b");
    public static final DeferredHolder<SoundEvent, SoundEvent> HY_IMP_3C = reg("hy_imp_3c");
    public static final DeferredHolder<SoundEvent, SoundEvent> HY_IMP_4 = reg("hy_imp_4");
    public static final DeferredHolder<SoundEvent, SoundEvent> HY_IMP_5A = reg("hy_imp_5a");
    public static final DeferredHolder<SoundEvent, SoundEvent> HY_IMP_5B = reg("hy_imp_5b");
    public static final DeferredHolder<SoundEvent, SoundEvent> HY_IMP_11 = reg("hy_imp_11");
    public static final DeferredHolder<SoundEvent, SoundEvent> HY_IMP_31 = reg("hy_imp_31");
    public static final DeferredHolder<SoundEvent, SoundEvent> HY_IMP_41 = reg("hy_imp_41");
    public static final DeferredHolder<SoundEvent, SoundEvent> HY_QTE = reg("hy_qte");
    public static final DeferredHolder<SoundEvent, SoundEvent> HY_QTE_DILIE = reg("hy_qte_dilie");
    public static final DeferredHolder<SoundEvent, SoundEvent> HY_IMP_QTE = reg("hy_imp_qte");

    public static final DeferredHolder<SoundEvent, SoundEvent> HL_NML_1 = reg("hl_nml_1");
    public static final DeferredHolder<SoundEvent, SoundEvent> HL_NML_2 = reg("hl_nml_2");
    public static final DeferredHolder<SoundEvent, SoundEvent> HL_NML_3 = reg("hl_nml_3");
    public static final DeferredHolder<SoundEvent, SoundEvent> HL_NML_4 = reg("hl_nml_4");
    public static final DeferredHolder<SoundEvent, SoundEvent> HL_NML_5 = reg("hl_nml_5");
    public static final DeferredHolder<SoundEvent, SoundEvent> HL_NML_6 = reg("hl_nml_6");
    public static final DeferredHolder<SoundEvent, SoundEvent> HL_DUAL_1 = reg("hl_dual_1");
    public static final DeferredHolder<SoundEvent, SoundEvent> HL_DUAL_2 = reg("hl_dual_2");
    public static final DeferredHolder<SoundEvent, SoundEvent> HL_DUAL_3 = reg("hl_dual_3");
    public static final DeferredHolder<SoundEvent, SoundEvent> HL_DUAL_4 = reg("hl_dual_4");
    public static final DeferredHolder<SoundEvent, SoundEvent> HL_RED_1 = reg("hl_red_1");
    public static final DeferredHolder<SoundEvent, SoundEvent> HL_RED_3 = reg("hl_red_3");
    public static final DeferredHolder<SoundEvent, SoundEvent> HL_YELLOW_1 = reg("hl_yellow_1");
    public static final DeferredHolder<SoundEvent, SoundEvent> HL_YELLOW_3 = reg("hl_yellow_3");
    public static final DeferredHolder<SoundEvent, SoundEvent> HL_YELLOW_1_DILIE = reg("hl_yellow_1_dilie");
    public static final DeferredHolder<SoundEvent, SoundEvent> HL_YELLOW_3_DILIE = reg("hl_yellow_3_dilie");
    public static final DeferredHolder<SoundEvent, SoundEvent> HL_BLUE_1 = reg("hl_blue_1");
    public static final DeferredHolder<SoundEvent, SoundEvent> HL_BLUE_3 = reg("hl_blue_3");
    public static final DeferredHolder<SoundEvent, SoundEvent> HL_ULT_START = reg("hl_ult_start");
    public static final DeferredHolder<SoundEvent, SoundEvent> HL_ULT_SLASH = reg("hl_ult_slash");
    public static final DeferredHolder<SoundEvent, SoundEvent> HL_ULT_SWORDARRAY = reg("hl_ult_swordarray");
    public static final DeferredHolder<SoundEvent, SoundEvent> HL_ULT_HOUJI = reg("hl_ult_houji");
    public static final DeferredHolder<SoundEvent, SoundEvent> HL_FLASH = reg("hl_flash");
    public static final DeferredHolder<SoundEvent, SoundEvent> HL_STATE_DUAL = reg("hl_state_dual");
    public static final DeferredHolder<SoundEvent, SoundEvent> HL_DUALBLADE = reg("hl_dualblade");
    public static final DeferredHolder<SoundEvent, SoundEvent> HL_IMP_YELLOW = reg("hl_imp_yellow");
    public static final DeferredHolder<SoundEvent, SoundEvent> HL_IMP_RED = reg("hl_imp_red");

    public static final DeferredHolder<SoundEvent, SoundEvent> LD_NML_1 = reg("ld_nml_1");
    public static final DeferredHolder<SoundEvent, SoundEvent> LD_NML_2 = reg("ld_nml_2");
    public static final DeferredHolder<SoundEvent, SoundEvent> LD_NML_3 = reg("ld_nml_3");
    public static final DeferredHolder<SoundEvent, SoundEvent> LD_NML_4 = reg("ld_nml_4");
    public static final DeferredHolder<SoundEvent, SoundEvent> LD_NML_5 = reg("ld_nml_5");
    public static final DeferredHolder<SoundEvent, SoundEvent> LD_NML_6 = reg("ld_nml_6");
    public static final DeferredHolder<SoundEvent, SoundEvent> LD_ECT_1 = reg("ld_ect_1");
    public static final DeferredHolder<SoundEvent, SoundEvent> LD_ECT_2 = reg("ld_ect_2");
    public static final DeferredHolder<SoundEvent, SoundEvent> LD_ECT_3 = reg("ld_ect_3");
    public static final DeferredHolder<SoundEvent, SoundEvent> LD_ECT_4 = reg("ld_ect_4");
    public static final DeferredHolder<SoundEvent, SoundEvent> LD_ECT_5 = reg("ld_ect_5");
    public static final DeferredHolder<SoundEvent, SoundEvent> LD_ECT_6 = reg("ld_ect_6");
    public static final DeferredHolder<SoundEvent, SoundEvent> LD_RED_1 = reg("ld_red_1");
    public static final DeferredHolder<SoundEvent, SoundEvent> LD_RED_3 = reg("ld_red_3");
    public static final DeferredHolder<SoundEvent, SoundEvent> LD_REDEX_1 = reg("ld_redex_1");
    public static final DeferredHolder<SoundEvent, SoundEvent> LD_REDEX_3 = reg("ld_redex_3");
    public static final DeferredHolder<SoundEvent, SoundEvent> LD_YELLOW_1_START = reg("ld_yellow_1_start");
    public static final DeferredHolder<SoundEvent, SoundEvent> LD_YELLOW_1_FIELD = reg("ld_yellow_1_field");
    public static final DeferredHolder<SoundEvent, SoundEvent> LD_YELLOW_3_START = reg("ld_yellow_3_start");
    public static final DeferredHolder<SoundEvent, SoundEvent> LD_YELLOW_3_FIELD = reg("ld_yellow_3_field");
    public static final DeferredHolder<SoundEvent, SoundEvent> LD_YELLOWEX_1 = reg("ld_yellowex_1");
    public static final DeferredHolder<SoundEvent, SoundEvent> LD_YELLOWEX_3 = reg("ld_yellowex_3");
    public static final DeferredHolder<SoundEvent, SoundEvent> LD_BLUE_1 = reg("ld_blue_1");
    public static final DeferredHolder<SoundEvent, SoundEvent> LD_BLUE_3 = reg("ld_blue_3");
    public static final DeferredHolder<SoundEvent, SoundEvent> LD_BLUEEX_1 = reg("ld_blueex_1");
    public static final DeferredHolder<SoundEvent, SoundEvent> LD_BLUEEX_3 = reg("ld_blueex_3");
    public static final DeferredHolder<SoundEvent, SoundEvent> LD_ULT = reg("ld_ult");
    public static final DeferredHolder<SoundEvent, SoundEvent> LD_ULT_NERF_1 = reg("ld_ult_nerf_1");
    public static final DeferredHolder<SoundEvent, SoundEvent> LD_ULT_NERF_2 = reg("ld_ult_nerf_2");
    public static final DeferredHolder<SoundEvent, SoundEvent> LD_ULT_NERF_3 = reg("ld_ult_nerf_3");
    public static final DeferredHolder<SoundEvent, SoundEvent> LD_ULT_NERF_4 = reg("ld_ult_nerf_4");
    public static final DeferredHolder<SoundEvent, SoundEvent> LD_ULT_WINGS = reg("ld_ult_wings");
    public static final DeferredHolder<SoundEvent, SoundEvent> LD_IAIDO = reg("ld_iaido");
    public static final DeferredHolder<SoundEvent, SoundEvent> LD_IMP_IAIDO_1 = reg("ld_imp_iaido_1");
    public static final DeferredHolder<SoundEvent, SoundEvent> LD_IMP_IAIDO_2 = reg("ld_imp_iaido_2");
    public static final DeferredHolder<SoundEvent, SoundEvent> LD_QTE = reg("ld_qte");
    public static final DeferredHolder<SoundEvent, SoundEvent> LD_QTE_SHOUJI_1 = reg("ld_qte_shouji_1");
    public static final DeferredHolder<SoundEvent, SoundEvent> LD_QTE_SHOUJI_2 = reg("ld_qte_shouji_2");
    public static final DeferredHolder<SoundEvent, SoundEvent> LD_QTE_SHOUJI_3 = reg("ld_qte_shouji_3");
    public static final DeferredHolder<SoundEvent, SoundEvent> LD_QTE_WUQI = reg("ld_qte_wuqi");
    public static final DeferredHolder<SoundEvent, SoundEvent> LD_EXELEC = reg("ld_exelec");
    public static final DeferredHolder<SoundEvent, SoundEvent> LD_INHALE = reg("ld_inhale");
    public static final DeferredHolder<SoundEvent, SoundEvent> LD_FLASH = reg("ld_flash");
    public static final DeferredHolder<SoundEvent, SoundEvent> LD_IMP_RED = reg("ld_imp_red");
    public static final DeferredHolder<SoundEvent, SoundEvent> LD_IMP_YELLOW = reg("ld_imp_yellow");
    public static final DeferredHolder<SoundEvent, SoundEvent> LD_IMP_BLUE = reg("ld_imp_blue");

    public static final DeferredHolder<SoundEvent, SoundEvent> VL_ACT_BORN = reg("vl_act_born");
    public static final DeferredHolder<SoundEvent, SoundEvent> VL_ACT_FLASH1 = reg("vl_act_flash1");
    public static final DeferredHolder<SoundEvent, SoundEvent> VL_ACT_FLASH2 = reg("vl_act_flash2");
    public static final DeferredHolder<SoundEvent, SoundEvent> VL_ACT_WIN = reg("vl_act_win");
    public static final DeferredHolder<SoundEvent, SoundEvent> VL_WUQI_XIAOSHI = reg("vl_wuqi_xiaoshi");
    public static final DeferredHolder<SoundEvent, SoundEvent> VL_WUQI_XIAOSHI_EX = reg("vl_wuqi_xiaoshi_ex");
    public static final DeferredHolder<SoundEvent, SoundEvent> VL_NML_1 = reg("vl_nml_1");
    public static final DeferredHolder<SoundEvent, SoundEvent> VL_NML_2 = reg("vl_nml_2");
    public static final DeferredHolder<SoundEvent, SoundEvent> VL_NML_3 = reg("vl_nml_3");
    public static final DeferredHolder<SoundEvent, SoundEvent> VL_NML_4 = reg("vl_nml_4");
    public static final DeferredHolder<SoundEvent, SoundEvent> VL_NML_5 = reg("vl_nml_5");
    public static final DeferredHolder<SoundEvent, SoundEvent> VL_NML_10 = reg("vl_nml_10");
    public static final DeferredHolder<SoundEvent, SoundEvent> VL_ATK_QTE = reg("vl_atk_qte");
    public static final DeferredHolder<SoundEvent, SoundEvent> VL_IMP_NM_1 = reg("vl_imp_nm_1");
    public static final DeferredHolder<SoundEvent, SoundEvent> VL_IMP_NM_2 = reg("vl_imp_nm_2");
    public static final DeferredHolder<SoundEvent, SoundEvent> VL_IMP_NM_3 = reg("vl_imp_nm_3");
    public static final DeferredHolder<SoundEvent, SoundEvent> VL_IMP_NM_4 = reg("vl_imp_nm_4");
    public static final DeferredHolder<SoundEvent, SoundEvent> VL_IMP_NM_5 = reg("vl_imp_nm_5");
    public static final DeferredHolder<SoundEvent, SoundEvent> VL_IMP_RED = reg("vl_imp_red");
    public static final DeferredHolder<SoundEvent, SoundEvent> VL_IMP_YELLOW = reg("vl_imp_yellow");
    public static final DeferredHolder<SoundEvent, SoundEvent> VL_IMP_YELLOW_DANDAO = reg("vl_imp_yellow_dandao");
    public static final DeferredHolder<SoundEvent, SoundEvent> VL_IMP_BLUE = reg("vl_imp_blue");
    public static final DeferredHolder<SoundEvent, SoundEvent> VL_IMP_ATK_DANDAO = reg("vl_imp_atk_dandao");
    public static final DeferredHolder<SoundEvent, SoundEvent> VL_IMP_ATK_1 = reg("vl_imp_atk_1");
    public static final DeferredHolder<SoundEvent, SoundEvent> VL_IMP_ATK_2 = reg("vl_imp_atk_2");
    public static final DeferredHolder<SoundEvent, SoundEvent> VL_IMP_ATK_3 = reg("vl_imp_atk_3");
    public static final DeferredHolder<SoundEvent, SoundEvent> VL_IMP_ATK_4 = reg("vl_imp_atk_4");
    public static final DeferredHolder<SoundEvent, SoundEvent> VL_IMP_ATK_5 = reg("vl_imp_atk_5");
    public static final DeferredHolder<SoundEvent, SoundEvent> VL_IMP_ULT_DANDAO = reg("vl_imp_ult_dandao");
    public static final DeferredHolder<SoundEvent, SoundEvent> VL_RED_1 = reg("vl_red_1");
    public static final DeferredHolder<SoundEvent, SoundEvent> VL_RED_3 = reg("vl_red_3");
    public static final DeferredHolder<SoundEvent, SoundEvent> VL_YELLOW_1 = reg("vl_yellow_1");
    public static final DeferredHolder<SoundEvent, SoundEvent> VL_YELLOW_3 = reg("vl_yellow_3");
    public static final DeferredHolder<SoundEvent, SoundEvent> VL_YELLOW_DANDAO = reg("vl_yellow_dandao");
    public static final DeferredHolder<SoundEvent, SoundEvent> VL_BLUE_1 = reg("vl_blue_1");
    public static final DeferredHolder<SoundEvent, SoundEvent> VL_BLUE_3 = reg("vl_blue_3");
    public static final DeferredHolder<SoundEvent, SoundEvent> VL_BLUE_DANDAO = reg("vl_blue_dandao");
    public static final DeferredHolder<SoundEvent, SoundEvent> VL_BLUE_DANDAO_EX = reg("vl_blue_dandao_ex");
    public static final DeferredHolder<SoundEvent, SoundEvent> VL_ATK_1 = reg("vl_atk_1");
    public static final DeferredHolder<SoundEvent, SoundEvent> VL_ATK_1_DANDAO = reg("vl_atk_1_dandao");
    public static final DeferredHolder<SoundEvent, SoundEvent> VL_ATK_2 = reg("vl_atk_2");
    public static final DeferredHolder<SoundEvent, SoundEvent> VL_ATK_2_DANDAO1 = reg("vl_atk_2_dandao1");
    public static final DeferredHolder<SoundEvent, SoundEvent> VL_ATK_2_DANDAO2 = reg("vl_atk_2_dandao2");
    public static final DeferredHolder<SoundEvent, SoundEvent> VL_ATK_3 = reg("vl_atk_3");
    public static final DeferredHolder<SoundEvent, SoundEvent> VL_ATK_3_DANDAO = reg("vl_atk_3_dandao");
    public static final DeferredHolder<SoundEvent, SoundEvent> VL_ATK_4 = reg("vl_atk_4");
    public static final DeferredHolder<SoundEvent, SoundEvent> VL_ATK_4_DANDAO = reg("vl_atk_4_dandao");
    public static final DeferredHolder<SoundEvent, SoundEvent> VL_ATK_5 = reg("vl_atk_5");
    public static final DeferredHolder<SoundEvent, SoundEvent> VL_ATK_5_DANDAO1 = reg("vl_atk_5_dandao1");
    public static final DeferredHolder<SoundEvent, SoundEvent> VL_ATK_5_DANDAO2 = reg("vl_atk_5_dandao2");
    public static final DeferredHolder<SoundEvent, SoundEvent> VL_ATK_EX_5 = reg("vl_atk_ex_5");
    public static final DeferredHolder<SoundEvent, SoundEvent> VL_ATK_EX_5_DANDAO1 = reg("vl_atk_ex_5_dandao1");
    public static final DeferredHolder<SoundEvent, SoundEvent> VL_ATK_EX_5_DANDAO2 = reg("vl_atk_ex_5_dandao2");
    public static final DeferredHolder<SoundEvent, SoundEvent> VL_ATK_EX_6 = reg("vl_atk_ex_6");
    public static final DeferredHolder<SoundEvent, SoundEvent> VL_ATK_EX_6_BUFF = reg("vl_atk_ex_6_buff");
    public static final DeferredHolder<SoundEvent, SoundEvent> VL_ATK_EX_6_DANDAO = reg("vl_atk_ex_6_dandao");
    public static final DeferredHolder<SoundEvent, SoundEvent> VL_ULT = reg("vl_ult");
    public static final DeferredHolder<SoundEvent, SoundEvent> VL_ULT_DANDAO = reg("vl_ult_dandao");
    public static final DeferredHolder<SoundEvent, SoundEvent> VL_ULT_DANDAO_EX = reg("vl_ult_dandao_ex");
    public static final DeferredHolder<SoundEvent, SoundEvent> VL_ULT_DANDAO_EX2 = reg("vl_ult_dandao_ex2");

    public static final DeferredHolder<SoundEvent, SoundEvent> YY_ACT_FLASH_1 = reg("yy_act_flash_1");
    public static final DeferredHolder<SoundEvent, SoundEvent> YY_ACT_FLASH_2 = reg("yy_act_flash_2");
    public static final DeferredHolder<SoundEvent, SoundEvent> YY_ATK_NM_1 = reg("yy_atk_nm_1");
    public static final DeferredHolder<SoundEvent, SoundEvent> YY_ATK_NM_2 = reg("yy_atk_nm_2");
    public static final DeferredHolder<SoundEvent, SoundEvent> YY_ATK_NM_2_DILIE = reg("yy_atk_nm_2_dilie");
    public static final DeferredHolder<SoundEvent, SoundEvent> YY_ATK_NM_3 = reg("yy_atk_nm_3");
    public static final DeferredHolder<SoundEvent, SoundEvent> YY_ATK_NM_3_DILIE = reg("yy_atk_nm_3_dilie");
    public static final DeferredHolder<SoundEvent, SoundEvent> YY_ATK_NM_3_XULI = reg("yy_atk_nm_3_xuli");
    public static final DeferredHolder<SoundEvent, SoundEvent> YY_ATK_NM_4 = reg("yy_atk_nm_4");
    public static final DeferredHolder<SoundEvent, SoundEvent> YY_ATK_NM_4_XULI = reg("yy_atk_nm_4_xuli");
    public static final DeferredHolder<SoundEvent, SoundEvent> YY_ATK_NM_5 = reg("yy_atk_nm_5");
    public static final DeferredHolder<SoundEvent, SoundEvent> YY_ATK_NM_5_ZHANSHA = reg("yy_atk_nm_5_zhansha");
    public static final DeferredHolder<SoundEvent, SoundEvent> YY_B_ACT_BORN = reg("yy_b_act_born");
    public static final DeferredHolder<SoundEvent, SoundEvent> YY_B_ACT_FLASH_1 = reg("yy_b_act_flash_1");
    public static final DeferredHolder<SoundEvent, SoundEvent> YY_B_ACT_FLASH_2 = reg("yy_b_act_flash_2");
    public static final DeferredHolder<SoundEvent, SoundEvent> YY_B_ACT_WIN = reg("yy_b_act_win");
    public static final DeferredHolder<SoundEvent, SoundEvent> YY_B_ATK_NM_1 = reg("yy_b_atk_nm_1");
    public static final DeferredHolder<SoundEvent, SoundEvent> YY_B_ATK_NM_1_DILIE = reg("yy_b_atk_nm_1_dilie");
    public static final DeferredHolder<SoundEvent, SoundEvent> YY_B_ATK_NM_2 = reg("yy_b_atk_nm_2");
    public static final DeferredHolder<SoundEvent, SoundEvent> YY_B_ATK_NM_2_XULI = reg("yy_b_atk_nm_2_xuli");
    public static final DeferredHolder<SoundEvent, SoundEvent> YY_B_ATK_NM_3 = reg("yy_b_atk_nm_3");
    public static final DeferredHolder<SoundEvent, SoundEvent> YY_B_ATK_NM_4 = reg("yy_b_atk_nm_4");
    public static final DeferredHolder<SoundEvent, SoundEvent> YY_B_ATK_NM_5_1 = reg("yy_b_atk_nm_5_1");
    public static final DeferredHolder<SoundEvent, SoundEvent> YY_B_ATK_NM_5_2 = reg("yy_b_atk_nm_5_2");
    public static final DeferredHolder<SoundEvent, SoundEvent> YY_B_ATK_NM_5_DILIE = reg("yy_b_atk_nm_5_dilie");
    public static final DeferredHolder<SoundEvent, SoundEvent> YY_B_ATK_QTE = reg("yy_b_atk_qte");
    public static final DeferredHolder<SoundEvent, SoundEvent> YY_B_IMP_BLUE = reg("yy_b_imp_blue");
    public static final DeferredHolder<SoundEvent, SoundEvent> YY_B_IMP_NM_1 = reg("yy_b_imp_nm_1");
    public static final DeferredHolder<SoundEvent, SoundEvent> YY_B_IMP_NM_2 = reg("yy_b_imp_nm_2");
    public static final DeferredHolder<SoundEvent, SoundEvent> YY_B_IMP_NM_3 = reg("yy_b_imp_nm_3");
    public static final DeferredHolder<SoundEvent, SoundEvent> YY_B_IMP_NM_4 = reg("yy_b_imp_nm_4");
    public static final DeferredHolder<SoundEvent, SoundEvent> YY_B_IMP_NM_5_1 = reg("yy_b_imp_nm_5_1");
    public static final DeferredHolder<SoundEvent, SoundEvent> YY_B_IMP_NM_5_2 = reg("yy_b_imp_nm_5_2");
    public static final DeferredHolder<SoundEvent, SoundEvent> YY_B_IMP_RED = reg("yy_b_imp_red");
    public static final DeferredHolder<SoundEvent, SoundEvent> YY_B_IMP_YELLOW = reg("yy_b_imp_yellow");
    public static final DeferredHolder<SoundEvent, SoundEvent> YY_B_SKILL_BLUE_1 = reg("yy_b_skill_blue_1");
    public static final DeferredHolder<SoundEvent, SoundEvent> YY_B_SKILL_BLUE_3 = reg("yy_b_skill_blue_3");
    public static final DeferredHolder<SoundEvent, SoundEvent> YY_B_SKILL_BLUE_DILIE = reg("yy_b_skill_blue_dilie");
    public static final DeferredHolder<SoundEvent, SoundEvent> YY_B_SKILL_RED_1 = reg("yy_b_skill_red_1");
    public static final DeferredHolder<SoundEvent, SoundEvent> YY_B_SKILL_RED_3 = reg("yy_b_skill_red_3");
    public static final DeferredHolder<SoundEvent, SoundEvent> YY_B_SKILL_ULTIMATE_1 = reg("yy_b_skill_ultimate_1");
    public static final DeferredHolder<SoundEvent, SoundEvent> YY_B_SKILL_ULTIMATE_1_DILIE = reg("yy_b_skill_ultimate_1_dilie");
    public static final DeferredHolder<SoundEvent, SoundEvent> YY_B_SKILL_ULTIMATE_1_FLY = reg("yy_b_skill_ultimate_1_fly");
    public static final DeferredHolder<SoundEvent, SoundEvent> YY_B_SKILL_ULTIMATE_2 = reg("yy_b_skill_ultimate_2");
    public static final DeferredHolder<SoundEvent, SoundEvent> YY_B_SKILL_ULTIMATE_2_DILIE = reg("yy_b_skill_ultimate_2_dilie");
    public static final DeferredHolder<SoundEvent, SoundEvent> YY_B_SKILL_ULTIMATE_SWITCH = reg("yy_b_skill_ultimate_switch");
    public static final DeferredHolder<SoundEvent, SoundEvent> YY_B_SKILL_YELLOW_1 = reg("yy_b_skill_yellow_1");
    public static final DeferredHolder<SoundEvent, SoundEvent> YY_B_SKILL_YELLOW_3 = reg("yy_b_skill_yellow_3");
    public static final DeferredHolder<SoundEvent, SoundEvent> YY_B_SKILL_YELLOW_CANYING = reg("yy_b_skill_yellow_canying");
    public static final DeferredHolder<SoundEvent, SoundEvent> YY_B_SKILL_YELLOW_START = reg("yy_b_skill_yellow_start");
    public static final DeferredHolder<SoundEvent, SoundEvent> YY_IMP_BLUE_1 = reg("yy_imp_blue_1");
    public static final DeferredHolder<SoundEvent, SoundEvent> YY_IMP_BLUE_2 = reg("yy_imp_blue_2");
    public static final DeferredHolder<SoundEvent, SoundEvent> YY_IMP_NM_1 = reg("yy_imp_nm_1");
    public static final DeferredHolder<SoundEvent, SoundEvent> YY_IMP_NM_2 = reg("yy_imp_nm_2");
    public static final DeferredHolder<SoundEvent, SoundEvent> YY_IMP_NM_3 = reg("yy_imp_nm_3");
    public static final DeferredHolder<SoundEvent, SoundEvent> YY_IMP_NM_4 = reg("yy_imp_nm_4");
    public static final DeferredHolder<SoundEvent, SoundEvent> YY_IMP_NM_5 = reg("yy_imp_nm_5");
    public static final DeferredHolder<SoundEvent, SoundEvent> YY_IMP_RED_1 = reg("yy_imp_red_1");
    public static final DeferredHolder<SoundEvent, SoundEvent> YY_IMP_RED_2 = reg("yy_imp_red_2");
    public static final DeferredHolder<SoundEvent, SoundEvent> YY_IMP_YELLOW_1 = reg("yy_imp_yellow_1");
    public static final DeferredHolder<SoundEvent, SoundEvent> YY_IMP_YELLOW_2 = reg("yy_imp_yellow_2");
    public static final DeferredHolder<SoundEvent, SoundEvent> YY_LUCIACISHA = reg("yy_luciacisha");
    public static final DeferredHolder<SoundEvent, SoundEvent> YY_SKILL_BLUE_1 = reg("yy_skill_blue_1");
    public static final DeferredHolder<SoundEvent, SoundEvent> YY_SKILL_BLUE_2 = reg("yy_skill_blue_2");
    public static final DeferredHolder<SoundEvent, SoundEvent> YY_SKILL_BLUE_DILIE_1 = reg("yy_skill_blue_dilie_1");
    public static final DeferredHolder<SoundEvent, SoundEvent> YY_SKILL_BLUE_DILIE_2 = reg("yy_skill_blue_dilie_2");
    public static final DeferredHolder<SoundEvent, SoundEvent> YY_SKILL_BLUE_DILIE_3 = reg("yy_skill_blue_dilie_3");
    public static final DeferredHolder<SoundEvent, SoundEvent> YY_SKILL_RED_1 = reg("yy_skill_red_1");
    public static final DeferredHolder<SoundEvent, SoundEvent> YY_SKILL_RED_CANYING = reg("yy_skill_red_canying");
    public static final DeferredHolder<SoundEvent, SoundEvent> YY_SKILL_RED_DILIE = reg("yy_skill_red_dilie");
    public static final DeferredHolder<SoundEvent, SoundEvent> YY_SKILL_YELLOW_1 = reg("yy_skill_yellow_1");
    public static final DeferredHolder<SoundEvent, SoundEvent> YY_SKILL_YELLOW_3 = reg("yy_skill_yellow_3");
    public static final DeferredHolder<SoundEvent, SoundEvent> YY_SKILL_YELLOW_BAOQI = reg("yy_skill_yellow_baoqi");
    public static final DeferredHolder<SoundEvent, SoundEvent> YY_SKILL_YELLOW_CANYING = reg("yy_skill_yellow_canying");
    public static final DeferredHolder<SoundEvent, SoundEvent> YY_SKILL_YELLOW_DILIE_1 = reg("yy_skill_yellow_dilie_1");
    public static final DeferredHolder<SoundEvent, SoundEvent> YY_SKILL_YELLOW_DILIE_2 = reg("yy_skill_yellow_dilie_2");

    public static final DeferredHolder<SoundEvent, SoundEvent> CM_DAOGUANG = reg("cm_daoguang");
    public static final DeferredHolder<SoundEvent, SoundEvent> CM_BAOZHA = reg("cm_baozha");
    public static final DeferredHolder<SoundEvent, SoundEvent> CM_KUOSAN = reg("cm_kuosan");
    public static final DeferredHolder<SoundEvent, SoundEvent> CM_SHOUJI_DARK = reg("cm_shouji_dark");
    public static final DeferredHolder<SoundEvent, SoundEvent> CM_LIGHTNINGFALL = reg("cm_lightningfall");
    public static final DeferredHolder<SoundEvent, SoundEvent> CM_LUOLEI = reg("cm_luolei");

    private static final Map<String, DeferredHolder<SoundEvent, SoundEvent>> FX_IMPACT = Map.ofEntries(
            Map.entry("r3_attack01shouji01", HY_IMP_1),
            Map.entry("r3_attack02shouji01", HY_IMP_2A),
            Map.entry("r3_attack02shouji02", HY_IMP_2B),
            Map.entry("r3_attack03shouji01", HY_IMP_3A),
            Map.entry("r3_attack03shouji02", HY_IMP_3B),
            Map.entry("r3_attack03shouji03", HY_IMP_3C),
            Map.entry("r3_attack04shouji", HY_IMP_4),
            Map.entry("r3_attack05shouji01", HY_IMP_5A),
            Map.entry("r3_attack05shouji02", HY_IMP_5B),
            Map.entry("r3_attack11shouji01", HY_IMP_11),
            Map.entry("r3_attack11shouji02", HY_IMP_11),
            Map.entry("r3_attack31shouji01", HY_IMP_31),
            Map.entry("r3_attack31shouji02", HY_IMP_31),
            Map.entry("r3_attack41shouji", HY_IMP_41),
            Map.entry("r1_attack31shouji", HL_IMP_YELLOW),
            Map.entry("r2_attack11shouji", LD_IMP_RED),
            Map.entry("r2_attack31shouji", LD_IMP_YELLOW),
            Map.entry("r2_attack21shouji02", LD_IMP_BLUE),

            Map.entry("vl_attack01shouji", VL_IMP_NM_1),
            Map.entry("vl_attack0201shouji", VL_IMP_NM_2),
            Map.entry("vl_attack0202shouji", VL_IMP_NM_2),
            Map.entry("vl_attack0301shouji", VL_IMP_NM_3),
            Map.entry("vl_attack0302shouji", VL_IMP_NM_3),
            Map.entry("vl_attack0401shouji", VL_IMP_NM_4),
            Map.entry("vl_attack0402shouji", VL_IMP_NM_4),
            Map.entry("vl_attack0403shouji", VL_IMP_NM_5),
            Map.entry("vl_attack0501shouji", VL_IMP_NM_5),
            Map.entry("vl_attack0502shouji", VL_IMP_NM_5),
            Map.entry("vl_attack11shouji", VL_IMP_RED),
            Map.entry("vl_attack21shouji", VL_IMP_BLUE),
            Map.entry("vl_attack31shouji", VL_IMP_YELLOW),
            Map.entry("vl_attack31dandaoshouji", VL_IMP_YELLOW_DANDAO),
            Map.entry("vl_attack41shouji", VL_IMP_ATK_1),
            Map.entry("vl_attack42shouji01", VL_IMP_ATK_2),
            Map.entry("vl_attack42shouji02", VL_IMP_ATK_2),
            Map.entry("vl_attack43shouji", VL_IMP_ATK_3),
            Map.entry("vl_attack44shouji", VL_IMP_ATK_4),
            Map.entry("vl_attack45shouji01", VL_IMP_ATK_5),
            Map.entry("vl_attack45shouji02", VL_IMP_ATK_5),
            Map.entry("vl_beidongshouji", VL_IMP_ATK_DANDAO),
            Map.entry("vl_attack51shouji", VL_IMP_ULT_DANDAO),

            Map.entry("yy_attack01ashouji", YY_IMP_NM_1),
            Map.entry("yy_attack02ashouji", YY_IMP_NM_2),
            Map.entry("yy_attack03ashouji", YY_IMP_NM_3),
            Map.entry("yy_attack04ashouji01", YY_IMP_NM_4),
            Map.entry("yy_attack05ashouji01", YY_IMP_NM_5),

            Map.entry("yy_attack01bshouji", YY_B_IMP_NM_1),
            Map.entry("yy_attack02bshouji", YY_B_IMP_NM_2),
            Map.entry("yy_attack03bshouji", YY_B_IMP_NM_3),
            Map.entry("yy_attack04bshouji01", YY_B_IMP_NM_4),
            Map.entry("yy_attack05bshouji01", YY_B_IMP_NM_5_1),
            Map.entry("yy_attack05bshouji02", YY_B_IMP_NM_5_2),

            Map.entry("yy_attack11ashouji01", YY_IMP_RED_1),
            Map.entry("yy_attack21ashouji01", YY_IMP_YELLOW_1),
            Map.entry("yy_attack31ashouji01", YY_IMP_BLUE_1),
            Map.entry("yy_attack11bshouji", YY_B_IMP_RED),
            Map.entry("yy_attack21bshouji", YY_B_IMP_BLUE),
            Map.entry("yy_attack31bshouji", YY_B_IMP_YELLOW));

    private ModSounds() {
    }

    private static DeferredHolder<SoundEvent, SoundEvent> reg(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(
                net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(IcyPunishing.MODID, name)));
    }

    public static void register(IEventBus bus) {
        SOUNDS.register(bus);
    }

    public static void play(Level level, double x, double y, double z, SoundEvent sound, float volume, float pitch) {
        level.playSound(null, x, y, z, sound, SoundSource.PLAYERS, volume, pitch);
    }

    public static SoundEvent fxImpactSound(String effectId) {
        DeferredHolder<SoundEvent, SoundEvent> h = FX_IMPACT.get(effectId);
        return h != null ? h.get() : null;
    }

    public static SoundEvent hyNml(int stage) {
        return switch (Math.max(1, Math.min(6, stage))) {
            case 1 -> HY_NML_1.get();
            case 2 -> HY_NML_2.get();
            case 3 -> HY_NML_3.get();
            case 4 -> HY_NML_4.get();
            case 5 -> HY_NML_5.get();
            default -> HY_NML_6.get();
        };
    }

    public static SoundEvent hyAtk(int n) {
        return switch (n) {
            case 42 -> HY_ATK42.get();
            case 43 -> HY_ATK43.get();
            case 44 -> HY_ATK44.get();
            default -> HY_ATK41.get();
        };
    }

    public static SoundEvent hyDandao(int n) {
        return switch (n) {
            case 42 -> HY_DANDAO42.get();
            case 43 -> HY_DANDAO43.get();
            case 44 -> HY_DANDAO44.get();
            default -> HY_DANDAO41.get();
        };
    }

    public static SoundEvent hlNml(int stage) {
        return switch (Math.max(1, Math.min(6, stage))) {
            case 1 -> HL_NML_1.get();
            case 2 -> HL_NML_2.get();
            case 3 -> HL_NML_3.get();
            case 4 -> HL_NML_4.get();
            case 5 -> HL_NML_5.get();
            default -> HL_NML_6.get();
        };
    }

    public static SoundEvent hlDual(int n) {
        return switch (Math.floorMod(n, 4)) {
            case 0 -> HL_DUAL_1.get();
            case 1 -> HL_DUAL_2.get();
            case 2 -> HL_DUAL_3.get();
            default -> HL_DUAL_4.get();
        };
    }

    public static SoundEvent ldNml(int stage) {
        return switch (Math.max(1, Math.min(6, stage))) {
            case 1 -> LD_NML_1.get();
            case 2 -> LD_NML_2.get();
            case 3 -> LD_NML_3.get();
            case 4 -> LD_NML_4.get();
            case 5 -> LD_NML_5.get();
            default -> LD_NML_6.get();
        };
    }

    public static SoundEvent ldEct(int stage) {
        return switch (Math.max(1, Math.min(6, stage))) {
            case 1 -> LD_ECT_1.get();
            case 2 -> LD_ECT_2.get();
            case 3 -> LD_ECT_3.get();
            case 4 -> LD_ECT_4.get();
            case 5 -> LD_ECT_5.get();
            default -> LD_ECT_6.get();
        };
    }

    public static SoundEvent vlNml(int stage) {
        return switch (stage) {
            case 1 -> VL_NML_1.get();
            case 2 -> VL_NML_2.get();
            case 3 -> VL_NML_3.get();
            case 4 -> VL_NML_4.get();
            case 5 -> VL_NML_5.get();
            default -> VL_NML_10.get();
        };
    }

    public static SoundEvent vlImpAtk(int stage) {
        return switch (Math.max(1, Math.min(5, stage))) {
            case 1 -> VL_IMP_ATK_1.get();
            case 2 -> VL_IMP_ATK_2.get();
            case 3 -> VL_IMP_ATK_3.get();
            case 4 -> VL_IMP_ATK_4.get();
            default -> VL_IMP_ATK_5.get();
        };
    }

    public static SoundEvent yyNml(int stage) {
        return switch (Math.max(1, Math.min(5, stage))) {
            case 1 -> YY_ATK_NM_1.get();
            case 2 -> YY_ATK_NM_2.get();
            case 3 -> YY_ATK_NM_3.get();
            case 4 -> YY_ATK_NM_4.get();
            default -> YY_ATK_NM_5.get();
        };
    }
}
