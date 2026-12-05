package com.example.core.design

import androidx.annotation.DrawableRes
import com.example.R
import java.util.Locale

enum class GarmentGalleryCategory(
    val code: String,
    val labelFr: String,
    val defaultCatalogCategory: String,
    val backdropStartHex: Long,
    val backdropEndHex: Long
) {
    HAUTS("hauts", "Hauts & Chemises", "Hauts", 0xFFEFF6FF, 0xFFDBEAFE),
    BAS("bas", "Pantalons & Bas", "Bas", 0xFFF1F5F9, 0xFFE2E8F0),
    COSTUMES("costumes", "Costumes & Vestes", "Costumes", 0xFFEEF2FF, 0xFFE0E7FF),
    ROBES("robes", "Robes & Cérémonie", "Robes", 0xFFFDF2F8, 0xFFFCE7F3),
    TRADITIONNEL("trad", "Traditionnel & Afrique", "Traditionnel", 0xFFFFFBEB, 0xFFFEF3C7),
    MAISON("maison", "Maison & Hôtellerie", "Maison & Linge", 0xFFECFEFF, 0xFFCFFAFE),
    SPORT("sport", "Sport & Loisirs", "Sport", 0xFFECFDF5, 0xFFD1FAE5),
    ENFANTS("enfants", "Enfants & Bébé", "Enfants", 0xFFFFF7ED, 0xFFFFEDD5),
    CHAUSSURES_SACS("sacs", "Chaussures & Sacs", "Chaussures & Sacs", 0xFFFAF5FF, 0xFFF3E8FF),
    ACCESSOIRES("acc", "Accessoires & Délicats", "Accessoires", 0xFFFEF2F2, 0xFFFEE2E2),
    PRO("pro", "Pro & Uniformes", "Tenues Pro", 0xFFF0FDF4, 0xFFDCFCE7),
    STUDIO("studio", "Studio & Spécialités", "Spécial", 0xFFF8FAFC, 0xFFE2E8F0)
}

enum class GarmentSilhouette {
    SHIRT_LONG,
    SHIRT_SHORT,
    POLO,
    TSHIRT,
    SWEATER,
    HOODIE,
    PANTS,
    JEANS,
    SHORTS,
    SKIRT,
    SUIT,
    BLAZER,
    COAT,
    PUFFER,
    DRESS,
    GOWN,
    JUMPSUIT,
    BOUBOU,
    CAFTAN,
    PAGNE_SET,
    BEDDING_FOLDED,
    DUVET,
    TOWEL_ROBE,
    CURTAIN,
    JERSEY,
    KIMONO,
    BABY_BODY,
    SHOE,
    BOOT,
    BAG,
    TIE_SCARF,
    HAT_CAP,
    UNIFORM_COAT,
    STUDIO_PHOTO
}

enum class GarmentPattern {
    SOLID,
    STRIPED,
    CHECKED,
    WAX_GEOMETRIC,
    EMBROIDERED_GOLD,
    DENIM,
    QUILTED,
    PLEATED,
    LACE_TRIM,
    SPORT_STRIPE,
    PIPING,
    DOTS
}

data class GarmentVisualAsset(
    val id: String,
    val labelFr: String,
    val category: GarmentGalleryCategory,
    val silhouette: GarmentSilhouette,
    val primaryHex: Long,
    val secondaryHex: Long,
    val accentHex: Long,
    val pattern: GarmentPattern = GarmentPattern.SOLID,
    val keywords: String = "",
    val suggestedWashPriceXof: Long = 500L,
    @param:DrawableRes val studioDrawableRes: Int? = null,
    val studioBadge: String? = null
)

object GarmentGalleryRegistry {

    private fun g(
        id: String,
        labelFr: String,
        cat: GarmentGalleryCategory,
        sil: GarmentSilhouette,
        primary: Long,
        secondary: Long,
        accent: Long,
        pattern: GarmentPattern = GarmentPattern.SOLID,
        keywords: String = "",
        price: Long = 500L,
        @DrawableRes studioRes: Int? = null,
        badge: String? = null
    ) = GarmentVisualAsset(id, labelFr, cat, sil, primary, secondary, accent, pattern, keywords, price, studioRes, badge)

    /**
     * 216 distinct built-in garment models (12 categories x 18 unique models each).
     * 100% embedded offline with zero network dependency.
     */
    val allAssets: List<GarmentVisualAsset> = listOf(
        // 1. HAUTS & CHEMISES (18)
        g("haut_chemise_blanche", "Chemise blanche classique", GarmentGalleryCategory.HAUTS, GarmentSilhouette.SHIRT_LONG, 0xFFFFFFFF, 0xFFE2E8F0, 0xFF1E3A8A, GarmentPattern.SOLID, "chemise bureau blanc coton", 500L),
        g("haut_chemise_bleu_ciel", "Chemise bleu ciel", GarmentGalleryCategory.HAUTS, GarmentSilhouette.SHIRT_LONG, 0xFFBAE6FD, 0xFF7DD3FC, 0xFF0369A1, GarmentPattern.SOLID, "chemise bleu oxford", 500L),
        g("haut_chemise_rayee", "Chemise rayée business", GarmentGalleryCategory.HAUTS, GarmentSilhouette.SHIRT_LONG, 0xFFF8FAFC, 0xFF3B82F6, 0xFF1E40AF, GarmentPattern.STRIPED, "chemise rayures bureau", 550L),
        g("haut_chemise_carreaux", "Chemise à carreaux", GarmentGalleryCategory.HAUTS, GarmentSilhouette.SHIRT_LONG, 0xFFDC2626, 0xFF1E293B, 0xFFF8FAFC, GarmentPattern.CHECKED, "chemise bucheron carreaux", 550L),
        g("haut_chemise_lin_beige", "Chemise en lin beige", GarmentGalleryCategory.HAUTS, GarmentSilhouette.SHIRT_LONG, 0xFFE7E0D3, 0xFFD6CCBA, 0xFF78716C, GarmentPattern.SOLID, "chemise lin ete beige", 600L),
        g("haut_chemise_noire", "Chemise noire soirée", GarmentGalleryCategory.HAUTS, GarmentSilhouette.SHIRT_LONG, 0xFF1E293B, 0xFF0F172A, 0xFFCBD5E1, GarmentPattern.SOLID, "chemise noire habilee", 550L),
        g("haut_chemise_jean", "Chemise en jean denim", GarmentGalleryCategory.HAUTS, GarmentSilhouette.SHIRT_LONG, 0xFF3B82F6, 0xFF1D4ED8, 0xFFF59E0B, GarmentPattern.DENIM, "chemise jean denim", 600L),
        g("haut_chemisette_blanche", "Chemisette manches courtes", GarmentGalleryCategory.HAUTS, GarmentSilhouette.SHIRT_SHORT, 0xFFFAFAFA, 0xFFCBD5E1, 0xFF334155, GarmentPattern.SOLID, "chemisette manches courtes ete", 450L),
        g("haut_chemisette_wax", "Chemisette motif wax", GarmentGalleryCategory.HAUTS, GarmentSilhouette.SHIRT_SHORT, 0xFFD97706, 0xFF0F766E, 0xFFFEF08A, GarmentPattern.WAX_GEOMETRIC, "chemisette pagne wax africain", 600L),
        g("haut_polo_marine", "Polo bleu marine", GarmentGalleryCategory.HAUTS, GarmentSilhouette.POLO, 0xFF1E3A8A, 0xFF172554, 0xFFFFFFFF, GarmentPattern.PIPING, "polo coton marine", 450L),
        g("haut_polo_blanc", "Polo blanc piqué", GarmentGalleryCategory.HAUTS, GarmentSilhouette.POLO, 0xFFFFFFFF, 0xFFE2E8F0, 0xFF0F766E, GarmentPattern.PIPING, "polo blanc pique", 450L),
        g("haut_polo_vert", "Polo vert émeraude", GarmentGalleryCategory.HAUTS, GarmentSilhouette.POLO, 0xFF059669, 0xFF047857, 0xFFD1FAE5, GarmentPattern.SOLID, "polo vert", 450L),
        g("haut_tshirt_blanc", "T-shirt blanc col rond", GarmentGalleryCategory.HAUTS, GarmentSilhouette.TSHIRT, 0xFFFFFFFF, 0xFFE2E8F0, 0xFF64748B, GarmentPattern.SOLID, "t-shirt tshirt blanc", 300L),
        g("haut_tshirt_noir", "T-shirt noir coton", GarmentGalleryCategory.HAUTS, GarmentSilhouette.TSHIRT, 0xFF1F2937, 0xFF111827, 0xFF9CA3AF, GarmentPattern.SOLID, "t-shirt noir", 300L),
        g("haut_tshirt_raye", "Marinière rayée", GarmentGalleryCategory.HAUTS, GarmentSilhouette.TSHIRT, 0xFFFFFFFF, 0xFF1D4ED8, 0xFF1E3A8A, GarmentPattern.STRIPED, "mariniere rayee t-shirt", 350L),
        g("haut_chemisier_soie", "Chemisier en soie rose", GarmentGalleryCategory.HAUTS, GarmentSilhouette.SHIRT_LONG, 0xFFFBCFE8, 0xFFF472B6, 0xFF9D174D, GarmentPattern.LACE_TRIM, "chemisier blouse soie femme", 800L),
        g("haut_pull_cachemire", "Pull col roulé cachemire", GarmentGalleryCategory.HAUTS, GarmentSilhouette.SWEATER, 0xFF7C2D12, 0xFF9A3412, 0xFFFED7AA, GarmentPattern.QUILTED, "pull laine cachemire tricot", 800L),
        g("haut_sweat_capuche", "Sweat à capuche hoodie", GarmentGalleryCategory.HAUTS, GarmentSilhouette.HOODIE, 0xFF475569, 0xFF334155, 0xFFF8FAFC, GarmentPattern.PIPING, "sweat capuche hoodie molleton", 650L),

        // 2. PANTALONS & BAS (18)
        g("bas_pantalon_costume_noir", "Pantalon costume noir", GarmentGalleryCategory.BAS, GarmentSilhouette.PANTS, 0xFF1E293B, 0xFF0F172A, 0xFF64748B, GarmentPattern.SOLID, "pantalon costume classique noir", 600L),
        g("bas_pantalon_costume_gris", "Pantalon gris anthracite", GarmentGalleryCategory.BAS, GarmentSilhouette.PANTS, 0xFF4B5563, 0xFF374151, 0xFFD1D5DB, GarmentPattern.SOLID, "pantalon gris bureau", 600L),
        g("bas_pantalon_marine", "Pantalon bleu marine", GarmentGalleryCategory.BAS, GarmentSilhouette.PANTS, 0xFF1E3A8A, 0xFF172554, 0xFF93C5FD, GarmentPattern.SOLID, "pantalon marine", 600L),
        g("bas_pantalon_raye", "Pantalon rayures tennis", GarmentGalleryCategory.BAS, GarmentSilhouette.PANTS, 0xFF1F2937, 0xFF94A3B8, 0xFFE2E8F0, GarmentPattern.STRIPED, "pantalon raye costume", 650L),
        g("bas_pantalon_blanc", "Pantalon blanc lin", GarmentGalleryCategory.BAS, GarmentSilhouette.PANTS, 0xFFF8FAFC, 0xFFE2E8F0, 0xFF94A3B8, GarmentPattern.SOLID, "pantalon blanc lin", 650L),
        g("bas_chino_beige", "Pantalon chino beige", GarmentGalleryCategory.BAS, GarmentSilhouette.PANTS, 0xFFD6C7A9, 0xFFC2AE8A, 0xFF78716C, GarmentPattern.SOLID, "chino beige coton", 550L),
        g("bas_chino_kaki", "Pantalon chino kaki", GarmentGalleryCategory.BAS, GarmentSilhouette.PANTS, 0xFF4D6B53, 0xFF3B523F, 0xFFD1D5DB, GarmentPattern.SOLID, "chino kaki cargo", 550L),
        g("bas_jean_brut", "Jean bleu brut", GarmentGalleryCategory.BAS, GarmentSilhouette.JEANS, 0xFF1D4ED8, 0xFF1E3A8A, 0xFFF59E0B, GarmentPattern.DENIM, "jean denim bleu", 500L),
        g("bas_jean_delave", "Jean bleu délavé", GarmentGalleryCategory.BAS, GarmentSilhouette.JEANS, 0xFF60A5FA, 0xFF3B82F6, 0xFFFDE68A, GarmentPattern.DENIM, "jean delave clair", 500L),
        g("bas_jean_noir", "Jean noir slim", GarmentGalleryCategory.BAS, GarmentSilhouette.JEANS, 0xFF18181B, 0xFF09090B, 0xFFA1A1AA, GarmentPattern.DENIM, "jean noir", 500L),
        g("bas_jogging_gris", "Pantalon jogging molleton", GarmentGalleryCategory.BAS, GarmentSilhouette.PANTS, 0xFF94A3B8, 0xFF64748B, 0xFFFFFFFF, GarmentPattern.SPORT_STRIPE, "jogging survetement", 450L),
        g("bas_short_beige", "Short bermuda beige", GarmentGalleryCategory.BAS, GarmentSilhouette.SHORTS, 0xFFD6C7A9, 0xFFB8A382, 0xFF78716C, GarmentPattern.SOLID, "short bermuda", 400L),
        g("bas_short_jean", "Short en jean", GarmentGalleryCategory.BAS, GarmentSilhouette.SHORTS, 0xFF3B82F6, 0xFF1D4ED8, 0xFFF59E0B, GarmentPattern.DENIM, "short jean", 400L),
        g("bas_jupe_crayon", "Jupe crayon noire", GarmentGalleryCategory.BAS, GarmentSilhouette.SKIRT, 0xFF1E293B, 0xFF0F172A, 0xFFE2E8F0, GarmentPattern.SOLID, "jupe crayon bureau", 500L),
        g("bas_jupe_plissee", "Jupe plissée bordeaux", GarmentGalleryCategory.BAS, GarmentSilhouette.SKIRT, 0xFF9F1239, 0xFF881337, 0xFFFECDD3, GarmentPattern.PLEATED, "jupe plissee femme", 650L),
        g("bas_jupe_wax", "Jupe longue en pagne wax", GarmentGalleryCategory.BAS, GarmentSilhouette.SKIRT, 0xFFEA580C, 0xFF0D9488, 0xFFFEF08A, GarmentPattern.WAX_GEOMETRIC, "jupe pagne wax", 650L),
        g("bas_jupe_jean", "Jupe en jean bleu", GarmentGalleryCategory.BAS, GarmentSilhouette.SKIRT, 0xFF2563EB, 0xFF1D4ED8, 0xFFF59E0B, GarmentPattern.DENIM, "jupe jean", 500L),
        g("bas_salopette", "Salopette en jean", GarmentGalleryCategory.BAS, GarmentSilhouette.JUMPSUIT, 0xFF2563EB, 0xFF1E40AF, 0xFFF59E0B, GarmentPattern.DENIM, "salopette combinaison jean", 750L),

        // 3. COSTUMES & VESTES (18)
        g("cost_2p_noir", "Costume 2 pièces noir", GarmentGalleryCategory.COSTUMES, GarmentSilhouette.SUIT, 0xFF1E293B, 0xFF0F172A, 0xFFFFFFFF, GarmentPattern.SOLID, "costume complet 2 pieces noir", 2000L),
        g("cost_2p_marine", "Costume 2 pièces marine", GarmentGalleryCategory.COSTUMES, GarmentSilhouette.SUIT, 0xFF1E3A8A, 0xFF172554, 0xFFBAE6FD, GarmentPattern.SOLID, "costume bleu marine", 2000L),
        g("cost_3p_gris", "Costume 3 pièces gris", GarmentGalleryCategory.COSTUMES, GarmentSilhouette.SUIT, 0xFF475569, 0xFF334155, 0xFFE2E8F0, GarmentPattern.PIPING, "costume 3 pieces gilet gris", 2500L),
        g("cost_smoking", "Smoking cérémonie noir", GarmentGalleryCategory.COSTUMES, GarmentSilhouette.SUIT, 0xFF09090B, 0xFF27272A, 0xFFFFFFFF, GarmentPattern.PIPING, "smoking mariage gala", 3000L),
        g("cost_costume_blanc", "Costume blanc mariage", GarmentGalleryCategory.COSTUMES, GarmentSilhouette.SUIT, 0xFFFAFAFA, 0xFFE2E8F0, 0xFFD97706, GarmentPattern.SOLID, "costume blanc ceremonie", 2500L),
        g("cost_costume_raye", "Costume rayures banquier", GarmentGalleryCategory.COSTUMES, GarmentSilhouette.SUIT, 0xFF1E293B, 0xFF94A3B8, 0xFFFFFFFF, GarmentPattern.STRIPED, "costume raye", 2200L),
        g("cost_blazer_marine", "Veste blazer bleu marine", GarmentGalleryCategory.COSTUMES, GarmentSilhouette.BLAZER, 0xFF1E40AF, 0xFF1E3A8A, 0xFFF59E0B, GarmentPattern.SOLID, "veste blazer homme femme", 1200L),
        g("cost_blazer_beige", "Veste blazer beige lin", GarmentGalleryCategory.COSTUMES, GarmentSilhouette.BLAZER, 0xFFD6C7A9, 0xFFB8A382, 0xFF78350F, GarmentPattern.SOLID, "veste lin beige", 1200L),
        g("cost_blazer_carreaux", "Veste blazer à carreaux", GarmentGalleryCategory.COSTUMES, GarmentSilhouette.BLAZER, 0xFF57534E, 0xFF292524, 0xFFD6D3D1, GarmentPattern.CHECKED, "veste carreaux tweed", 1300L),
        g("cost_blazer_bordeaux", "Veste velours bordeaux", GarmentGalleryCategory.COSTUMES, GarmentSilhouette.BLAZER, 0xFF881337, 0xFF4C0519, 0xFFFDA4AF, GarmentPattern.SOLID, "veste velours soiree", 1500L),
        g("cost_trench_beige", "Trench-coat beige", GarmentGalleryCategory.COSTUMES, GarmentSilhouette.COAT, 0xFFD6C09E, 0xFFB0956E, 0xFF78350F, GarmentPattern.PIPING, "trench impermeable manteau", 1800L),
        g("cost_manteau_laine", "Manteau long en laine", GarmentGalleryCategory.COSTUMES, GarmentSilhouette.COAT, 0xFF334155, 0xFF1E293B, 0xFFCBD5E1, GarmentPattern.SOLID, "manteau laine hiver pardessus", 2000L),
        g("cost_manteau_camel", "Manteau camel classique", GarmentGalleryCategory.COSTUMES, GarmentSilhouette.COAT, 0xFFB45309, 0xFF92400E, 0xFFFDE68A, GarmentPattern.SOLID, "manteau camel", 2000L),
        g("cost_doudoune_noire", "Doudoune matelassée noire", GarmentGalleryCategory.COSTUMES, GarmentSilhouette.PUFFER, 0xFF18181B, 0xFF27272A, 0xFF94A3B8, GarmentPattern.QUILTED, "doudoune blouson plumes", 1800L),
        g("cost_doudoune_rouge", "Doudoune rouge sport", GarmentGalleryCategory.COSTUMES, GarmentSilhouette.PUFFER, 0xFFDC2626, 0xFF991B1B, 0xFFFFFFFF, GarmentPattern.QUILTED, "doudoune rouge", 1800L),
        g("cost_blouson_cuir", "Blouson en cuir noir", GarmentGalleryCategory.COSTUMES, GarmentSilhouette.BLAZER, 0xFF1C1917, 0xFF0C0A09, 0xFFD4D4D8, GarmentPattern.PIPING, "blouson cuir perfecto", 2500L),
        g("cost_blouson_daim", "Veste en daim marron", GarmentGalleryCategory.COSTUMES, GarmentSilhouette.BLAZER, 0xFF92400E, 0xFF78350F, 0xFFFDE68A, GarmentPattern.SOLID, "veste daim nubuck", 2500L),
        g("cost_veste_jean", "Veste en jean denim", GarmentGalleryCategory.COSTUMES, GarmentSilhouette.BLAZER, 0xFF2563EB, 0xFF1E40AF, 0xFFF59E0B, GarmentPattern.DENIM, "veste jean blouson", 900L),

        // 4. ROBES & CEREMONIE (18)
        g("robe_soiree_rouge", "Robe de soirée rouge", GarmentGalleryCategory.ROBES, GarmentSilhouette.GOWN, 0xFFBE123C, 0xFF881337, 0xFFFECDD3, GarmentPattern.PLEATED, "robe soiree gala rouge", 2000L),
        g("robe_soiree_noire", "Robe longue noire", GarmentGalleryCategory.ROBES, GarmentSilhouette.GOWN, 0xFF18181B, 0xFF09090B, 0xFFE4E4E7, GarmentPattern.LACE_TRIM, "robe noire cocktail", 1800L),
        g("robe_mariee_blanche", "Robe de mariée dentelle", GarmentGalleryCategory.ROBES, GarmentSilhouette.GOWN, 0xFFFFFFFF, 0xFFF1F5F9, 0xFFFDE68A, GarmentPattern.LACE_TRIM, "robe mariee mariage blanc", 8000L),
        g("robe_cocktail_bleue", "Robe cocktail bleu roi", GarmentGalleryCategory.ROBES, GarmentSilhouette.DRESS, 0xFF1D4ED8, 0xFF1E3A8A, 0xFFBFDBFE, GarmentPattern.SOLID, "robe cocktail bleu", 1500L),
        g("robe_emeraude", "Robe satin vert émeraude", GarmentGalleryCategory.ROBES, GarmentSilhouette.GOWN, 0xFF047857, 0xFF065F46, 0xFFA7F3D0, GarmentPattern.PLEATED, "robe satin vert", 2000L),
        g("robe_doree", "Robe gala dorée pailletée", GarmentGalleryCategory.ROBES, GarmentSilhouette.GOWN, 0xFFD97706, 0xFFB45309, 0xFFFEF08A, GarmentPattern.EMBROIDERED_GOLD, "robe paillettes or soiree", 2500L),
        g("robe_ete_fleurie", "Robe d'été à pois", GarmentGalleryCategory.ROBES, GarmentSilhouette.DRESS, 0xFFEC4899, 0xFFDB2777, 0xFFFFFFFF, GarmentPattern.DOTS, "robe ete legere", 1000L),
        g("robe_wax_courte", "Robe courte pagne wax", GarmentGalleryCategory.ROBES, GarmentSilhouette.DRESS, 0xFFEA580C, 0xFF0F766E, 0xFFFDE047, GarmentPattern.WAX_GEOMETRIC, "robe pagne wax", 1200L),
        g("robe_wax_longue", "Robe longue pagne soirée", GarmentGalleryCategory.ROBES, GarmentSilhouette.GOWN, 0xFF7C3AED, 0xFFD97706, 0xFFFEF08A, GarmentPattern.WAX_GEOMETRIC, "robe longue wax ceremonie", 1800L),
        g("robe_chemise", "Robe-chemise beige", GarmentGalleryCategory.ROBES, GarmentSilhouette.DRESS, 0xFFD6C7A9, 0xFFB8A382, 0xFF78350F, GarmentPattern.PIPING, "robe chemise bureau", 1100L),
        g("robe_plissee_lilas", "Robe plissée lilas", GarmentGalleryCategory.ROBES, GarmentSilhouette.DRESS, 0xFFA855F7, 0xFF7E22CE, 0xFFF3E8FF, GarmentPattern.PLEATED, "robe plissee", 1400L),
        g("robe_dentelle_ivoire", "Robe dentelle ivoire", GarmentGalleryCategory.ROBES, GarmentSilhouette.DRESS, 0xFFFFFBEB, 0xFFFEF3C7, 0xFFD97706, GarmentPattern.LACE_TRIM, "robe dentelle bapteme", 1800L),
        g("robe_pull_laine", "Robe-pull en maille", GarmentGalleryCategory.ROBES, GarmentSilhouette.DRESS, 0xFF64748B, 0xFF475569, 0xFFE2E8F0, GarmentPattern.QUILTED, "robe pull maille", 1200L),
        g("robe_combinaison_noire", "Combinaison pantalon noire", GarmentGalleryCategory.ROBES, GarmentSilhouette.JUMPSUIT, 0xFF1E293B, 0xFF0F172A, 0xFFF59E0B, GarmentPattern.PIPING, "combinaison femme soiree", 1500L),
        g("robe_combinaison_blanche", "Combinaison blanche chic", GarmentGalleryCategory.ROBES, GarmentSilhouette.JUMPSUIT, 0xFFF8FAFC, 0xFFE2E8F0, 0xFF94A3B8, GarmentPattern.SOLID, "combinaison blanche", 1500L),
        g("robe_tailleur_femme", "Tailleur femme 2 pièces", GarmentGalleryCategory.ROBES, GarmentSilhouette.SUIT, 0xFF9D174D, 0xFF831843, 0xFFFCE7F3, GarmentPattern.SOLID, "tailleur jupe veste femme", 2000L),
        g("robe_soie_champagne", "Robe en soie champagne", GarmentGalleryCategory.ROBES, GarmentSilhouette.GOWN, 0xFFFDE68A, 0xFFF59E0B, 0xFFFFFFFF, GarmentPattern.SOLID, "robe soie delicate", 2200L),
        g("robe_tulle_bal", "Robe de bal en tulle", GarmentGalleryCategory.ROBES, GarmentSilhouette.GOWN, 0xFF0284C7, 0xFF0369A1, 0xFFE0F2FE, GarmentPattern.LACE_TRIM, "robe bal princesse tulle", 3000L),

        // 5. TRADITIONNEL & AFRIQUE (18)
        g("trad_boubou_blanc_or", "Grand boubou blanc brodé or", GarmentGalleryCategory.TRADITIONNEL, GarmentSilhouette.BOUBOU, 0xFFFFFFFF, 0xFFE2E8F0, 0xFFD97706, GarmentPattern.EMBROIDERED_GOLD, "grand boubou bazin blanc brode", 2000L),
        g("trad_boubou_royal", "Grand boubou bleu royal", GarmentGalleryCategory.TRADITIONNEL, GarmentSilhouette.BOUBOU, 0xFF1D4ED8, 0xFF1E3A8A, 0xFFFBBF24, GarmentPattern.EMBROIDERED_GOLD, "boubou bleu bazin riche", 2200L),
        g("trad_boubou_emeraude", "Boubou bazin vert émeraude", GarmentGalleryCategory.TRADITIONNEL, GarmentSilhouette.BOUBOU, 0xFF047857, 0xFF064E3B, 0xFFFDE047, GarmentPattern.EMBROIDERED_GOLD, "boubou vert bazin", 2200L),
        g("trad_boubou_bordeaux", "Boubou bazin bordeaux", GarmentGalleryCategory.TRADITIONNEL, GarmentSilhouette.BOUBOU, 0xFF881337, 0xFF4C0519, 0xFFFBBF24, GarmentPattern.EMBROIDERED_GOLD, "boubou bordeaux ceremonie", 2200L),
        g("trad_boubou_or", "Boubou doré cérémonie", GarmentGalleryCategory.TRADITIONNEL, GarmentSilhouette.BOUBOU, 0xFFD97706, 0xFFB45309, 0xFFFFFBEB, GarmentPattern.EMBROIDERED_GOLD, "boubou or mariage", 2500L),
        g("trad_boubou_noir_argent", "Boubou noir broderie argent", GarmentGalleryCategory.TRADITIONNEL, GarmentSilhouette.BOUBOU, 0xFF18181B, 0xFF09090B, 0xFFE2E8F0, GarmentPattern.EMBROIDERED_GOLD, "boubou noir argent", 2200L),
        g("trad_boubou_violet", "Grand boubou violet impérial", GarmentGalleryCategory.TRADITIONNEL, GarmentSilhouette.BOUBOU, 0xFF6D28D9, 0xFF4C1D95, 0xFFFDE047, GarmentPattern.EMBROIDERED_GOLD, "boubou violet", 2200L),
        g("trad_caftan_blanc", "Caftan brodé blanc", GarmentGalleryCategory.TRADITIONNEL, GarmentSilhouette.CAFTAN, 0xFFFAFAFA, 0xFFE2E8F0, 0xFFD97706, GarmentPattern.EMBROIDERED_GOLD, "caftan tunique homme", 1500L),
        g("trad_caftan_turquoise", "Caftan turquoise brodé", GarmentGalleryCategory.TRADITIONNEL, GarmentSilhouette.CAFTAN, 0xFF0D9488, 0xFF115E59, 0xFFFDE047, GarmentPattern.EMBROIDERED_GOLD, "caftan turquoise", 1500L),
        g("trad_caftan_marocain", "Caftan femme brodé or", GarmentGalleryCategory.TRADITIONNEL, GarmentSilhouette.GOWN, 0xFF0F766E, 0xFF134E4A, 0xFFFBBF24, GarmentPattern.EMBROIDERED_GOLD, "caftan takchita femme", 2800L),
        g("trad_pagne_wax_soleil", "Ensemble pagne wax soleil", GarmentGalleryCategory.TRADITIONNEL, GarmentSilhouette.PAGNE_SET, 0xFFEA580C, 0xFF0F766E, 0xFFFDE047, GarmentPattern.WAX_GEOMETRIC, "ensemble pagne wax complet", 1500L),
        g("trad_pagne_wax_indigo", "Ensemble pagne wax indigo", GarmentGalleryCategory.TRADITIONNEL, GarmentSilhouette.PAGNE_SET, 0xFF1E40AF, 0xFFDB2777, 0xFFFDE047, GarmentPattern.WAX_GEOMETRIC, "pagne wax bleu indigo", 1500L),
        g("trad_kita_kente", "Pagne tissé Kita / Kenté", GarmentGalleryCategory.TRADITIONNEL, GarmentSilhouette.PAGNE_SET, 0xFFD97706, 0xFF15803D, 0xFFDC2626, GarmentPattern.CHECKED, "kita kente tisse royaume", 2500L),
        g("trad_faso_dan_fani", "Tenue Faso Dan Fani", GarmentGalleryCategory.TRADITIONNEL, GarmentSilhouette.CAFTAN, 0xFF1E3A8A, 0xFFF8FAFC, 0xFFD97706, GarmentPattern.STRIPED, "faso dan fani tisse", 1800L),
        g("trad_bogolan", "Tunique Bogolan terre", GarmentGalleryCategory.TRADITIONNEL, GarmentSilhouette.CAFTAN, 0xFF92400E, 0xFF451A03, 0xFFFEF3C7, GarmentPattern.WAX_GEOMETRIC, "bogolan tunique traditionnelle", 1500L),
        g("trad_dashiki", "Tunique Dashiki colorée", GarmentGalleryCategory.TRADITIONNEL, GarmentSilhouette.SHIRT_SHORT, 0xFFDC2626, 0xFFF59E0B, 0xFF15803D, GarmentPattern.WAX_GEOMETRIC, "dashiki tunique", 900L),
        g("trad_djellaba_sable", "Djellaba sable à capuche", GarmentGalleryCategory.TRADITIONNEL, GarmentSilhouette.BOUBOU, 0xFFD6C7A9, 0xFFB8A382, 0xFF78350F, GarmentPattern.PIPING, "djellaba qamis", 1500L),
        g("trad_robe_bazin_femme", "Robe bazin riche brodée", GarmentGalleryCategory.TRADITIONNEL, GarmentSilhouette.GOWN, 0xFFBE185D, 0xFF831843, 0xFFFDE047, GarmentPattern.EMBROIDERED_GOLD, "robe bazin femme ceremonie", 2500L),

        // 6. MAISON & HOTELLERIE (18)
        g("maison_drap_blanc", "Drap plat blanc hôtel", GarmentGalleryCategory.MAISON, GarmentSilhouette.BEDDING_FOLDED, 0xFFFFFFFF, 0xFFE2E8F0, 0xFF38BDF8, GarmentPattern.PIPING, "drap lit blanc hotel", 1000L),
        g("maison_drap_housse", "Drap-housse coton", GarmentGalleryCategory.MAISON, GarmentSilhouette.BEDDING_FOLDED, 0xFFE0F2FE, 0xFFBAE6FD, 0xFF0284C7, GarmentPattern.SOLID, "drap housse lit", 1000L),
        g("maison_parure_lit", "Parure de lit complète", GarmentGalleryCategory.MAISON, GarmentSilhouette.BEDDING_FOLDED, 0xFFEDE9FE, 0xFFDDD6FE, 0xFF7C3AED, GarmentPattern.STRIPED, "parure draps taies", 2000L),
        g("maison_couette_1p", "Couette 1 place blanche", GarmentGalleryCategory.MAISON, GarmentSilhouette.DUVET, 0xFFFFFFFF, 0xFFE2E8F0, 0xFF94A3B8, GarmentPattern.QUILTED, "couette 1 place lit", 2500L),
        g("maison_couette_2p", "Couette 2 places king", GarmentGalleryCategory.MAISON, GarmentSilhouette.DUVET, 0xFFF0F9FF, 0xFFBAE6FD, 0xFF0369A1, GarmentPattern.QUILTED, "couette 2 places grande", 3500L),
        g("maison_housse_couette", "Housse de couette rayée", GarmentGalleryCategory.MAISON, GarmentSilhouette.DUVET, 0xFFF8FAFC, 0xFFCBD5E1, 0xFF475569, GarmentPattern.STRIPED, "housse couette", 1500L),
        g("maison_couverture_laine", "Couverture épaisse laine", GarmentGalleryCategory.MAISON, GarmentSilhouette.DUVET, 0xFF92400E, 0xFF78350F, 0xFFFDE68A, GarmentPattern.CHECKED, "couverture laine polaire", 2500L),
        g("maison_plaid", "Plaid canapé doux", GarmentGalleryCategory.MAISON, GarmentSilhouette.BEDDING_FOLDED, 0xFF0F766E, 0xFF115E59, 0xFF99F6E4, GarmentPattern.QUILTED, "plaid couverture salon", 1500L),
        g("maison_oreiller", "Oreiller / Coussin", GarmentGalleryCategory.MAISON, GarmentSilhouette.DUVET, 0xFFFAFAFA, 0xFFE2E8F0, 0xFF64748B, GarmentPattern.PIPING, "oreiller coussin", 1000L),
        g("maison_taie_oreiller", "Taie d'oreiller brodée", GarmentGalleryCategory.MAISON, GarmentSilhouette.BEDDING_FOLDED, 0xFFFFFBEB, 0xFFFEF3C7, 0xFFD97706, GarmentPattern.LACE_TRIM, "taie oreiller", 400L),
        g("maison_serviette_bain", "Serviette de bain éponge", GarmentGalleryCategory.MAISON, GarmentSilhouette.BEDDING_FOLDED, 0xFF0284C7, 0xFF0369A1, 0xFFE0F2FE, GarmentPattern.STRIPED, "serviette bain eponge", 500L),
        g("maison_peignoir_blanc", "Peignoir de bain hôtel", GarmentGalleryCategory.MAISON, GarmentSilhouette.TOWEL_ROBE, 0xFFFFFFFF, 0xFFE2E8F0, 0xFF0284C7, GarmentPattern.PIPING, "peignoir sortie bain spa", 1200L),
        g("maison_nappe_blanche", "Nappe de table banquet", GarmentGalleryCategory.MAISON, GarmentSilhouette.BEDDING_FOLDED, 0xFFFFFFFF, 0xFFF1F5F9, 0xFFD97706, GarmentPattern.LACE_TRIM, "nappe table restaurant", 1500L),
        g("maison_nappe_bordeaux", "Nappe cérémonie bordeaux", GarmentGalleryCategory.MAISON, GarmentSilhouette.BEDDING_FOLDED, 0xFF9F1239, 0xFF881337, 0xFFFDE047, GarmentPattern.EMBROIDERED_GOLD, "nappe fete bordeaux", 1500L),
        g("maison_rideau_voilage", "Voilage rideau blanc", GarmentGalleryCategory.MAISON, GarmentSilhouette.CURTAIN, 0xFFF8FAFC, 0xFFE2E8F0, 0xFF94A3B8, GarmentPattern.PLEATED, "voilage rideau fenetre", 1500L),
        g("maison_rideau_occultant", "Rideau occultant lourd", GarmentGalleryCategory.MAISON, GarmentSilhouette.CURTAIN, 0xFF334155, 0xFF1E293B, 0xFFD97706, GarmentPattern.PLEATED, "rideau double tenture", 2500L),
        g("maison_tapis_salon", "Tapis de salon", GarmentGalleryCategory.MAISON, GarmentSilhouette.DUVET, 0xFF7C2D12, 0xFF9A3412, 0xFFFDE68A, GarmentPattern.WAX_GEOMETRIC, "tapis moquette salon", 4000L),
        g("maison_housse_canape", "Housse de canapé", GarmentGalleryCategory.MAISON, GarmentSilhouette.BEDDING_FOLDED, 0xFF64748B, 0xFF475569, 0xFFE2E8F0, GarmentPattern.SOLID, "housse canape fauteuil", 3000L),

        // 7. SPORT & LOISIRS (18)
        g("sport_maillot_foot", "Maillot de football", GarmentGalleryCategory.SPORT, GarmentSilhouette.JERSEY, 0xFFEA580C, 0xFF15803D, 0xFFFFFFFF, GarmentPattern.SPORT_STRIPE, "maillot foot sport equipe", 400L),
        g("sport_maillot_basket", "Maillot de basketball", GarmentGalleryCategory.SPORT, GarmentSilhouette.JERSEY, 0xFF1D4ED8, 0xFFF59E0B, 0xFFFFFFFF, GarmentPattern.PIPING, "maillot basket debardeur", 400L),
        g("sport_maillot_vert", "Maillot entraînement vert", GarmentGalleryCategory.SPORT, GarmentSilhouette.JERSEY, 0xFF16A34A, 0xFF15803D, 0xFFFFFFFF, GarmentPattern.SPORT_STRIPE, "maillot sport vert", 400L),
        g("sport_survetement_noir", "Survêtement complet noir", GarmentGalleryCategory.SPORT, GarmentSilhouette.HOODIE, 0xFF18181B, 0xFF27272A, 0xFF38BDF8, GarmentPattern.SPORT_STRIPE, "survetement jogging ensemble", 900L),
        g("sport_survetement_bleu", "Veste survêtement bleue", GarmentGalleryCategory.SPORT, GarmentSilhouette.HOODIE, 0xFF2563EB, 0xFF1E40AF, 0xFFFFFFFF, GarmentPattern.SPORT_STRIPE, "veste sport track", 700L),
        g("sport_short_foot", "Short de sport", GarmentGalleryCategory.SPORT, GarmentSilhouette.SHORTS, 0xFF1E293B, 0xFF0F172A, 0xFF22C55E, GarmentPattern.SPORT_STRIPE, "short football running", 350L),
        g("sport_kimono_judo", "Kimono judo / karaté blanc", GarmentGalleryCategory.SPORT, GarmentSilhouette.KIMONO, 0xFFFFFFFF, 0xFFE2E8F0, 0xFF18181B, GarmentPattern.PIPING, "kimono judo karate arts martiaux", 1200L),
        g("sport_kimono_bleu", "Kimono compétition bleu", GarmentGalleryCategory.SPORT, GarmentSilhouette.KIMONO, 0xFF1D4ED8, 0xFF1E3A8A, 0xFF18181B, GarmentPattern.PIPING, "kimono bleu judo", 1200L),
        g("sport_coupe_vent", "Veste coupe-vent running", GarmentGalleryCategory.SPORT, GarmentSilhouette.HOODIE, 0xFF0EA5E9, 0xFF0284C7, 0xFFFEF08A, GarmentPattern.SPORT_STRIPE, "coupe vent kway pluie", 800L),
        g("sport_polaire", "Veste polaire randonnée", GarmentGalleryCategory.SPORT, GarmentSilhouette.SWEATER, 0xFF065F46, 0xFF064E3B, 0xFF6EE7B7, GarmentPattern.PIPING, "polaire randonnee", 900L),
        g("sport_legging", "Legging fitness", GarmentGalleryCategory.SPORT, GarmentSilhouette.PANTS, 0xFF312E81, 0xFF1E1B4B, 0xFFEC4899, GarmentPattern.SPORT_STRIPE, "legging yoga gym", 450L),
        g("sport_polo_tennis", "Polo tennis blanc", GarmentGalleryCategory.SPORT, GarmentSilhouette.POLO, 0xFFFFFFFF, 0xFFE2E8F0, 0xFF16A34A, GarmentPattern.SPORT_STRIPE, "polo tennis golf", 500L),
        g("sport_jupe_tennis", "Jupe plissée tennis", GarmentGalleryCategory.SPORT, GarmentSilhouette.SKIRT, 0xFFFFFFFF, 0xFFE2E8F0, 0xFF1D4ED8, GarmentPattern.PLEATED, "jupe tennis", 450L),
        g("sport_veste_ski", "Blouson ski technique", GarmentGalleryCategory.SPORT, GarmentSilhouette.PUFFER, 0xFF0369A1, 0xFF0C4A6E, 0xFFF97316, GarmentPattern.QUILTED, "blouson ski montagne", 2200L),
        g("sport_maillot_cyclisme", "Maillot cyclisme zippé", GarmentGalleryCategory.SPORT, GarmentSilhouette.JERSEY, 0xFFEAB308, 0xFF18181B, 0xFFFFFFFF, GarmentPattern.SPORT_STRIPE, "maillot velo cyclisme", 500L),
        g("sport_combinaison_moto", "Blouson moto renforcé", GarmentGalleryCategory.SPORT, GarmentSilhouette.BLAZER, 0xFF18181B, 0xFFDC2626, 0xFFFFFFFF, GarmentPattern.SPORT_STRIPE, "blouson moto cuir", 2500L),
        g("sport_sweat_club", "Sweat club universitaire", GarmentGalleryCategory.SPORT, GarmentSilhouette.SWEATER, 0xFF991B1B, 0xFF7F1D1D, 0xFFFDE68A, GarmentPattern.PIPING, "sweat universitaire teddy", 750L),
        g("sport_sac_sport", "Sac de sport toile", GarmentGalleryCategory.SPORT, GarmentSilhouette.BAG, 0xFF1E293B, 0xFF0F172A, 0xFF10B981, GarmentPattern.SPORT_STRIPE, "sac sport gym", 1200L),

        // 8. ENFANTS & BEBE (18)
        g("enf_uniforme_ecole", "Uniforme scolaire kaki/bleu", GarmentGalleryCategory.ENFANTS, GarmentSilhouette.SHIRT_SHORT, 0xFFD6C7A9, 0xFF1E3A8A, 0xFFFFFFFF, GarmentPattern.PIPING, "uniforme ecole scolaire", 350L),
        g("enf_chemise_ecole", "Chemise scolaire enfant", GarmentGalleryCategory.ENFANTS, GarmentSilhouette.SHIRT_LONG, 0xFFE0F2FE, 0xFFBAE6FD, 0xFF1D4ED8, GarmentPattern.SOLID, "chemise enfant ecole", 300L),
        g("enf_robe_ecoliere", "Robe écolière plissée", GarmentGalleryCategory.ENFANTS, GarmentSilhouette.DRESS, 0xFF1E3A8A, 0xFF172554, 0xFFFFFFFF, GarmentPattern.PLEATED, "robe ecole fille", 450L),
        g("enf_robe_fete", "Robe de fête enfant", GarmentGalleryCategory.ENFANTS, GarmentSilhouette.DRESS, 0xFFF472B6, 0xFFDB2777, 0xFFFFFFFF, GarmentPattern.LACE_TRIM, "robe ceremonie fille", 800L),
        g("enf_costume_garcon", "Costume cérémonie garçon", GarmentGalleryCategory.ENFANTS, GarmentSilhouette.SUIT, 0xFF1E3A8A, 0xFF172554, 0xFFFFFFFF, GarmentPattern.SOLID, "costume enfant garcon", 1200L),
        g("enf_boubou_enfant", "Boubou brodé enfant", GarmentGalleryCategory.ENFANTS, GarmentSilhouette.BOUBOU, 0xFF0EA5E9, 0xFF0284C7, 0xFFFDE047, GarmentPattern.EMBROIDERED_GOLD, "boubou enfant fete", 1000L),
        g("enf_body_bebe", "Body bébé coton doux", GarmentGalleryCategory.ENFANTS, GarmentSilhouette.BABY_BODY, 0xFFFEF3C7, 0xFFFDE68A, 0xFFF59E0B, GarmentPattern.DOTS, "body bebe layette", 250L),
        g("enf_pyjama_bebe", "Grenouillère pyjama bébé", GarmentGalleryCategory.ENFANTS, GarmentSilhouette.BABY_BODY, 0xFFDBEAFE, 0xFFBFDBFE, 0xFF3B82F6, GarmentPattern.DOTS, "pyjama grenouillere bebe", 350L),
        g("enf_gigoteuse", "Gigoteuse / Turbulette", GarmentGalleryCategory.ENFANTS, GarmentSilhouette.DUVET, 0xFFFCE7F3, 0xFFFBCFE8, 0xFFEC4899, GarmentPattern.QUILTED, "gigoteuse turbulette bebe", 700L),
        g("enf_tshirt_enfant", "T-shirt enfant coloré", GarmentGalleryCategory.ENFANTS, GarmentSilhouette.TSHIRT, 0xFFF59E0B, 0xFFD97706, 0xFFFFFFFF, GarmentPattern.STRIPED, "tshirt enfant", 250L),
        g("enf_jean_enfant", "Jean enfant", GarmentGalleryCategory.ENFANTS, GarmentSilhouette.JEANS, 0xFF3B82F6, 0xFF2563EB, 0xFFF59E0B, GarmentPattern.DENIM, "jean pantalon enfant", 350L),
        g("enf_short_enfant", "Short enfant", GarmentGalleryCategory.ENFANTS, GarmentSilhouette.SHORTS, 0xFF10B981, 0xFF059669, 0xFFFFFFFF, GarmentPattern.SOLID, "short enfant", 250L),
        g("enf_pull_enfant", "Pull chaud enfant", GarmentGalleryCategory.ENFANTS, GarmentSilhouette.SWEATER, 0xFFEA580C, 0xFFC2410C, 0xFFFFEDD5, GarmentPattern.STRIPED, "pull tricot enfant", 450L),
        g("enf_doudoune_enfant", "Doudoune enfant", GarmentGalleryCategory.ENFANTS, GarmentSilhouette.PUFFER, 0xFF7C3AED, 0xFF5B21B6, 0xFFEDE9FE, GarmentPattern.QUILTED, "doudoune blouson enfant", 900L),
        g("enf_salopette_bebe", "Salopette bébé", GarmentGalleryCategory.ENFANTS, GarmentSilhouette.JUMPSUIT, 0xFF60A5FA, 0xFF3B82F6, 0xFFFDE047, GarmentPattern.DENIM, "salopette bebe", 450L),
        g("enf_couverture_bebe", "Couverture bébé douce", GarmentGalleryCategory.ENFANTS, GarmentSilhouette.BEDDING_FOLDED, 0xFFCCFBF1, 0xFF99F6E4, 0xFF0D9488, GarmentPattern.DOTS, "couverture bebe berceau", 600L),
        g("enf_baskets_enfant", "Baskets enfant", GarmentGalleryCategory.ENFANTS, GarmentSilhouette.SHOE, 0xFF2563EB, 0xFFFFFFFF, 0xFFF59E0B, GarmentPattern.SPORT_STRIPE, "chaussures baskets enfant", 800L),
        g("enf_cartable", "Sac à dos / Cartable scolaire", GarmentGalleryCategory.ENFANTS, GarmentSilhouette.BAG, 0xFFDC2626, 0xFF991B1B, 0xFFFDE047, GarmentPattern.PIPING, "cartable sac ecole", 1000L),

        // 9. CHAUSSURES & SACS (18)
        g("sac_baskets_blanches", "Baskets blanches cuir/toile", GarmentGalleryCategory.CHAUSSURES_SACS, GarmentSilhouette.SHOE, 0xFFFFFFFF, 0xFFE2E8F0, 0xFF1D4ED8, GarmentPattern.SPORT_STRIPE, "baskets sneakers blanches", 1500L),
        g("sac_baskets_sport", "Sneakers running couleur", GarmentGalleryCategory.CHAUSSURES_SACS, GarmentSilhouette.SHOE, 0xFF0F172A, 0xFF10B981, 0xFFFFFFFF, GarmentPattern.SPORT_STRIPE, "sneakers running sport", 1500L),
        g("sac_baskets_daim", "Baskets en daim gris", GarmentGalleryCategory.CHAUSSURES_SACS, GarmentSilhouette.SHOE, 0xFF64748B, 0xFF475569, 0xFFFFFFFF, GarmentPattern.SOLID, "baskets daim nubuck", 1800L),
        g("sac_derbies_noirs", "Chaussures derbies cuir noir", GarmentGalleryCategory.CHAUSSURES_SACS, GarmentSilhouette.SHOE, 0xFF18181B, 0xFF09090B, 0xFF71717A, GarmentPattern.PIPING, "chaussures ville cuir noir", 1800L),
        g("sac_mocassins_marron", "Mocassins cuir marron", GarmentGalleryCategory.CHAUSSURES_SACS, GarmentSilhouette.SHOE, 0xFF92400E, 0xFF78350F, 0xFFFBBF24, GarmentPattern.SOLID, "mocassins cuir marron", 1800L),
        g("sac_escarpins", "Escarpins de soirée", GarmentGalleryCategory.CHAUSSURES_SACS, GarmentSilhouette.SHOE, 0xFFBE123C, 0xFF881337, 0xFFFECDD3, GarmentPattern.SOLID, "escarpins talons femme", 1800L),
        g("sac_bottines_cuir", "Bottines en cuir noir", GarmentGalleryCategory.CHAUSSURES_SACS, GarmentSilhouette.BOOT, 0xFF1C1917, 0xFF0C0A09, 0xFFD4D4D8, GarmentPattern.PIPING, "bottines boots cuir", 2200L),
        g("sac_bottes_daim", "Bottes en daim camel", GarmentGalleryCategory.CHAUSSURES_SACS, GarmentSilhouette.BOOT, 0xFFB45309, 0xFF78350F, 0xFFFDE68A, GarmentPattern.SOLID, "bottes daim camel", 2500L),
        g("sac_sandales", "Sandales cuir / tissu", GarmentGalleryCategory.CHAUSSURES_SACS, GarmentSilhouette.SHOE, 0xFFD97706, 0xFF92400E, 0xFFFEF3C7, GarmentPattern.SOLID, "sandales ete", 1000L),
        g("sac_babouches", "Babouches traditionnelles", GarmentGalleryCategory.CHAUSSURES_SACS, GarmentSilhouette.SHOE, 0xFFCA8A04, 0xFF854D0E, 0xFFFEF08A, GarmentPattern.EMBROIDERED_GOLD, "babouches cuir trad", 1200L),
        g("sac_main_cuir", "Sac à main en cuir", GarmentGalleryCategory.CHAUSSURES_SACS, GarmentSilhouette.BAG, 0xFF7C2D12, 0xFF431407, 0xFFFBBF24, GarmentPattern.PIPING, "sac a main cuir femme", 2500L),
        g("sac_main_noir", "Sac à main luxe noir", GarmentGalleryCategory.CHAUSSURES_SACS, GarmentSilhouette.BAG, 0xFF18181B, 0xFF09090B, 0xFFF59E0B, GarmentPattern.QUILTED, "sac main noir luxe", 3000L),
        g("sac_dos_toile", "Sac à dos toile / nylon", GarmentGalleryCategory.CHAUSSURES_SACS, GarmentSilhouette.BAG, 0xFF334155, 0xFF1E293B, 0xFF38BDF8, GarmentPattern.PIPING, "sac a dos voyage", 1500L),
        g("sac_cabas_tissu", "Sac cabas en toile", GarmentGalleryCategory.CHAUSSURES_SACS, GarmentSilhouette.BAG, 0xFFE7E0D3, 0xFFD6CCBA, 0xFF0F766E, GarmentPattern.STRIPED, "sac cabas tote bag", 1000L),
        g("sac_pochette", "Pochette soirée brodée", GarmentGalleryCategory.CHAUSSURES_SACS, GarmentSilhouette.BAG, 0xFF9D174D, 0xFF831843, 0xFFFDE047, GarmentPattern.EMBROIDERED_GOLD, "pochette soiree", 1500L),
        g("sac_voyage", "Sac de voyage week-end", GarmentGalleryCategory.CHAUSSURES_SACS, GarmentSilhouette.BAG, 0xFF1E3A8A, 0xFF172554, 0xFFD97706, GarmentPattern.PIPING, "sac voyage weekend", 2200L),
        g("sac_valise_tissu", "Valise cabine textile", GarmentGalleryCategory.CHAUSSURES_SACS, GarmentSilhouette.BAG, 0xFF475569, 0xFF334155, 0xFF94A3B8, GarmentPattern.SOLID, "valise bagage cabine", 3000L),
        g("sac_porte_costume", "Housse porte-costume", GarmentGalleryCategory.CHAUSSURES_SACS, GarmentSilhouette.COAT, 0xFF1E293B, 0xFF0F172A, 0xFF38BDF8, GarmentPattern.PIPING, "housse costume voyage", 1000L),

        // 10. ACCESSOIRES & DELICATS (18)
        g("acc_cravate_soie", "Cravate en soie marine", GarmentGalleryCategory.ACCESSOIRES, GarmentSilhouette.TIE_SCARF, 0xFF1E3A8A, 0xFF172554, 0xFFEF4444, GarmentPattern.STRIPED, "cravate soie", 500L),
        g("acc_cravate_rouge", "Cravate soie bordeaux", GarmentGalleryCategory.ACCESSOIRES, GarmentSilhouette.TIE_SCARF, 0xFF9F1239, 0xFF881337, 0xFFFDE68A, GarmentPattern.DOTS, "cravate bordeaux", 500L),
        g("acc_noeud_papillon", "Nœud papillon cérémonie", GarmentGalleryCategory.ACCESSOIRES, GarmentSilhouette.TIE_SCARF, 0xFF18181B, 0xFF27272A, 0xFFFFFFFF, GarmentPattern.SOLID, "noeud papillon gala", 500L),
        g("acc_foulard_soie", "Foulard / Carré de soie", GarmentGalleryCategory.ACCESSOIRES, GarmentSilhouette.TIE_SCARF, 0xFFDB2777, 0xFF7C3AED, 0xFFFDE047, GarmentPattern.WAX_GEOMETRIC, "foulard carre soie", 700L),
        g("acc_echarpe_laine", "Écharpe en laine / cachemire", GarmentGalleryCategory.ACCESSOIRES, GarmentSilhouette.TIE_SCARF, 0xFFB45309, 0xFF78350F, 0xFFFEF3C7, GarmentPattern.CHECKED, "echarpe laine cachemire", 700L),
        g("acc_chale_ceremonie", "Châle / Étole de soirée", GarmentGalleryCategory.ACCESSOIRES, GarmentSilhouette.TIE_SCARF, 0xFF0D9488, 0xFF0F766E, 0xFFFDE047, GarmentPattern.EMBROIDERED_GOLD, "chale etole mariage", 900L),
        g("acc_chapeau_feutre", "Chapeau feutre / Fedora", GarmentGalleryCategory.ACCESSOIRES, GarmentSilhouette.HAT_CAP, 0xFF44403C, 0xFF292524, 0xFFD97706, GarmentPattern.PIPING, "chapeau feutre fedora", 1000L),
        g("acc_casquette", "Casquette toile / sport", GarmentGalleryCategory.ACCESSOIRES, GarmentSilhouette.HAT_CAP, 0xFF1D4ED8, 0xFF1E3A8A, 0xFFFFFFFF, GarmentPattern.SPORT_STRIPE, "casquette cap", 600L),
        g("acc_bonnet_laine", "Bonnet en laine", GarmentGalleryCategory.ACCESSOIRES, GarmentSilhouette.HAT_CAP, 0xFF64748B, 0xFF475569, 0xFFE2E8F0, GarmentPattern.QUILTED, "bonnet laine", 400L),
        g("acc_kufi_trad", "Chapeau traditionnel Kufi", GarmentGalleryCategory.ACCESSOIRES, GarmentSilhouette.HAT_CAP, 0xFFFFFFFF, 0xFFE2E8F0, 0xFFD97706, GarmentPattern.EMBROIDERED_GOLD, "chapeau kufi bonnet traditionnel", 600L),
        g("acc_voile_mariee", "Voile de mariée dentelle", GarmentGalleryCategory.ACCESSOIRES, GarmentSilhouette.CURTAIN, 0xFFFFFFFF, 0xFFF1F5F9, 0xFFFDE68A, GarmentPattern.LACE_TRIM, "voile mariee tulle", 1500L),
        g("acc_headwrap_moussor", "Foulard de tête / Moussor", GarmentGalleryCategory.ACCESSOIRES, GarmentSilhouette.HAT_CAP, 0xFFEA580C, 0xFF0D9488, 0xFFFDE047, GarmentPattern.WAX_GEOMETRIC, "foulard tete moussor gele", 700L),
        g("acc_gants_cuir", "Gants cuir / laine", GarmentGalleryCategory.ACCESSOIRES, GarmentSilhouette.BAG, 0xFF292524, 0xFF1C1917, 0xFFA8A29E, GarmentPattern.SOLID, "gants cuir", 800L),
        g("acc_lingerie_delicate", "Lingerie délicate dentelle", GarmentGalleryCategory.ACCESSOIRES, GarmentSilhouette.DRESS, 0xFFF43F5E, 0xFFE11D48, 0xFFFFE4E6, GarmentPattern.LACE_TRIM, "lingerie soie dentelle", 600L),
        g("acc_nuisette_soie", "Nuisette en soie", GarmentGalleryCategory.ACCESSOIRES, GarmentSilhouette.DRESS, 0xFFEC4899, 0xFFBE185D, 0xFFFCE7F3, GarmentPattern.LACE_TRIM, "nuisette soie satin", 700L),
        g("acc_chaussettes_lot", "Lot chaussettes / collants", GarmentGalleryCategory.ACCESSOIRES, GarmentSilhouette.BOOT, 0xFF334155, 0xFF1E293B, 0xFFCBD5E1, GarmentPattern.STRIPED, "chaussettes collants", 300L),
        g("acc_peluche", "Peluche / Doudou nettoyé", GarmentGalleryCategory.ACCESSOIRES, GarmentSilhouette.BABY_BODY, 0xFFD97706, 0xFFB45309, 0xFFFEF3C7, GarmentPattern.SOLID, "peluche doudou", 1000L),
        g("acc_ceinture_tissu", "Ceinture tissu / Obi", GarmentGalleryCategory.ACCESSOIRES, GarmentSilhouette.TIE_SCARF, 0xFF78350F, 0xFF451A03, 0xFFFBBF24, GarmentPattern.PIPING, "ceinture tissu", 400L),

        // 11. PRO & UNIFORMES (18)
        g("pro_blouse_medecin", "Blouse médicale blanche", GarmentGalleryCategory.PRO, GarmentSilhouette.UNIFORM_COAT, 0xFFFFFFFF, 0xFFE2E8F0, 0xFF0EA5E9, GarmentPattern.PIPING, "blouse medecin hopital labo", 700L),
        g("pro_tunique_infirmier", "Tunique infirmière bleu", GarmentGalleryCategory.PRO, GarmentSilhouette.SHIRT_SHORT, 0xFF0284C7, 0xFF0369A1, 0xFFFFFFFF, GarmentPattern.PIPING, "tunique infirmier clinique", 550L),
        g("pro_veste_chef", "Veste chef cuisinier", GarmentGalleryCategory.PRO, GarmentSilhouette.UNIFORM_COAT, 0xFFFFFFFF, 0xFFF1F5F9, 0xFF18181B, GarmentPattern.PIPING, "veste cuisine chef restaurant", 800L),
        g("pro_tablier_cuisine", "Tablier de cuisine / serveur", GarmentGalleryCategory.PRO, GarmentSilhouette.SKIRT, 0xFF1E293B, 0xFF0F172A, 0xFFFFFFFF, GarmentPattern.STRIPED, "tablier restaurant cafe", 500L),
        g("pro_toge_avocat", "Toge d'avocat / magistrat", GarmentGalleryCategory.PRO, GarmentSilhouette.BOUBOU, 0xFF09090B, 0xFF18181B, 0xFFFFFFFF, GarmentPattern.PLEATED, "toge avocat magistrat robe", 2500L),
        g("pro_toge_universite", "Toge universitaire cérémonie", GarmentGalleryCategory.PRO, GarmentSilhouette.BOUBOU, 0xFF1E3A8A, 0xFF172554, 0xFFFBBF24, GarmentPattern.PIPING, "toge diplome universite", 2000L),
        g("pro_combinaison_atelier", "Combinaison mécanicien bleu", GarmentGalleryCategory.PRO, GarmentSilhouette.JUMPSUIT, 0xFF1D4ED8, 0xFF1E3A8A, 0xFFF59E0B, GarmentPattern.PIPING, "combinaison travail bleu atelier", 1200L),
        g("pro_gilet_securite", "Gilet haute visibilité", GarmentGalleryCategory.PRO, GarmentSilhouette.JERSEY, 0xFFEAB308, 0xFFCA8A04, 0xFFE2E8F0, GarmentPattern.SPORT_STRIPE, "gilet chantier securite fluo", 600L),
        g("pro_uniforme_securite", "Uniforme agent de sécurité", GarmentGalleryCategory.PRO, GarmentSilhouette.SHIRT_LONG, 0xFF1E293B, 0xFF0F172A, 0xFF38BDF8, GarmentPattern.PIPING, "uniforme vigile securite", 800L),
        g("pro_uniforme_pilote", "Uniforme pilote / aviation", GarmentGalleryCategory.PRO, GarmentSilhouette.SUIT, 0xFF172554, 0xFF0F172A, 0xFFFBBF24, GarmentPattern.PIPING, "uniforme pilote compagnie", 2200L),
        g("pro_treillis", "Tenue treillis militaire", GarmentGalleryCategory.PRO, GarmentSilhouette.UNIFORM_COAT, 0xFF3F6212, 0xFF365314, 0xFF713F12, GarmentPattern.CHECKED, "treillis militaire uniforme", 1200L),
        g("pro_chemise_entreprise", "Chemise corporate brodée", GarmentGalleryCategory.PRO, GarmentSilhouette.SHIRT_LONG, 0xFFDBEAFE, 0xFF93C5FD, 0xFF1E40AF, GarmentPattern.SOLID, "chemise entreprise banque", 550L),
        g("pro_polo_entreprise", "Polo d'équipe entreprise", GarmentGalleryCategory.PRO, GarmentSilhouette.POLO, 0xFF0F766E, 0xFF115E59, 0xFFFFFFFF, GarmentPattern.PIPING, "polo entreprise logo", 450L),
        g("pro_tailleur_hotesse", "Tailleur hôtesse d'accueil", GarmentGalleryCategory.PRO, GarmentSilhouette.SUIT, 0xFF1E40AF, 0xFF1E3A8A, 0xFFEF4444, GarmentPattern.PIPING, "tailleur hotesse accueil", 1800L),
        g("pro_pantalon_chantier", "Pantalon multipoches chantier", GarmentGalleryCategory.PRO, GarmentSilhouette.PANTS, 0xFF475569, 0xFF334155, 0xFFF97316, GarmentPattern.PIPING, "pantalon travail chantier", 700L),
        g("pro_veste_hotel", "Veste groom / réception hôtel", GarmentGalleryCategory.PRO, GarmentSilhouette.BLAZER, 0xFF881337, 0xFF4C0519, 0xFFFBBF24, GarmentPattern.PIPING, "veste hotel reception", 1400L),
        g("pro_soutane_aube", "Aube / Tenue liturgique", GarmentGalleryCategory.PRO, GarmentSilhouette.CAFTAN, 0xFFFFFFFF, 0xFFF1F5F9, 0xFFD97706, GarmentPattern.EMBROIDERED_GOLD, "aube soutane chorale eglise", 1500L),
        g("pro_blouse_esthetique", "Tunique spa / esthétique", GarmentGalleryCategory.PRO, GarmentSilhouette.KIMONO, 0xFF18181B, 0xFF27272A, 0xFFD97706, GarmentPattern.PIPING, "tunique spa salon coiffure", 650L),

        // 12. STUDIO PRESSING & SPECIALITES (18)
        g("studio_chemise_premium", "Photo Studio • Chemise premium", GarmentGalleryCategory.STUDIO, GarmentSilhouette.STUDIO_PHOTO, 0xFF1E3A8A, 0xFF2563EB, 0xFFFFFFFF, GarmentPattern.SOLID, "studio photo chemise premium", 600L, R.drawable.img_garment_shirt, "STUDIO"),
        g("studio_chemise_repassage", "Studio • Repassage vapeur chemise", GarmentGalleryCategory.STUDIO, GarmentSilhouette.STUDIO_PHOTO, 0xFF0284C7, 0xFF0369A1, 0xFFE0F2FE, GarmentPattern.SOLID, "studio repassage vapeur", 400L, R.drawable.img_garment_shirt, "VAPEUR"),
        g("studio_chemise_express", "Studio • Chemise Express 12h", GarmentGalleryCategory.STUDIO, GarmentSilhouette.STUDIO_PHOTO, 0xFFD97706, 0xFFB45309, 0xFFFEF3C7, GarmentPattern.SOLID, "studio express urgent", 900L, R.drawable.img_garment_shirt, "EXPRESS"),
        g("studio_chemise_amidon", "Studio • Chemise amidonnée", GarmentGalleryCategory.STUDIO, GarmentSilhouette.STUDIO_PHOTO, 0xFF0F766E, 0xFF115E59, 0xFFCCFBF1, GarmentPattern.SOLID, "studio amidon col", 700L, R.drawable.img_garment_shirt, "AMIDON"),
        g("studio_costume_sec", "Photo Studio • Costume à sec", GarmentGalleryCategory.STUDIO, GarmentSilhouette.STUDIO_PHOTO, 0xFF1E293B, 0xFF0F172A, 0xFFFFFFFF, GarmentPattern.SOLID, "studio costume nettoyage a sec", 2200L, R.drawable.img_garment_suit, "À SEC"),
        g("studio_costume_gala", "Studio • Tenue gala / mariage", GarmentGalleryCategory.STUDIO, GarmentSilhouette.STUDIO_PHOTO, 0xFF4C1D95, 0xFF2E1065, 0xFFFDE047, GarmentPattern.SOLID, "studio mariage gala vip", 3000L, R.drawable.img_garment_suit, "GALA"),
        g("studio_costume_soie", "Studio • Soie & matières délicates", GarmentGalleryCategory.STUDIO, GarmentSilhouette.STUDIO_PHOTO, 0xFF9D174D, 0xFF831843, 0xFFFCE7F3, GarmentPattern.SOLID, "studio soie cachemire delicat", 2500L, R.drawable.img_garment_suit, "DÉLICAT"),
        g("studio_costume_imper", "Studio • Imperméabilisation", GarmentGalleryCategory.STUDIO, GarmentSilhouette.STUDIO_PHOTO, 0xFF0369A1, 0xFF0C4A6E, 0xFFBAE6FD, GarmentPattern.SOLID, "studio impermeabilisation manteau", 2000L, R.drawable.img_garment_suit, "PROTECT"),
        g("studio_trad_bazin", "Photo Studio • Grand Boubou Bazin", GarmentGalleryCategory.STUDIO, GarmentSilhouette.STUDIO_PHOTO, 0xFFB45309, 0xFF78350F, 0xFFFEF08A, GarmentPattern.SOLID, "studio boubou bazin brillant", 2500L, R.drawable.img_garment_traditional, "BAZIN"),
        g("studio_trad_amidonnage", "Studio • Bazin tapé & glacé", GarmentGalleryCategory.STUDIO, GarmentSilhouette.STUDIO_PHOTO, 0xFFD97706, 0xFF92400E, 0xFFFFFFFF, GarmentPattern.SOLID, "studio bazin tape glace", 3000L, R.drawable.img_garment_traditional, "GLACÉ"),
        g("studio_trad_broderie", "Studio • Broderie main délicate", GarmentGalleryCategory.STUDIO, GarmentSilhouette.STUDIO_PHOTO, 0xFF047857, 0xFF064E3B, 0xFFFDE047, GarmentPattern.SOLID, "studio broderie traditionnelle", 2200L, R.drawable.img_garment_traditional, "BRODÉ"),
        g("studio_casual_jean", "Photo Studio • Jean & Casual", GarmentGalleryCategory.STUDIO, GarmentSilhouette.STUDIO_PHOTO, 0xFF1D4ED8, 0xFF1E3A8A, 0xFFBFDBFE, GarmentPattern.SOLID, "studio jean pantalon casual", 550L, R.drawable.img_garment_casual, "CASUAL"),
        g("studio_casual_detachage", "Studio • Détachage expert", GarmentGalleryCategory.STUDIO, GarmentSilhouette.STUDIO_PHOTO, 0xFFDC2626, 0xFF991B1B, 0xFFFEE2E2, GarmentPattern.SOLID, "studio detachage tache huile vin", 1000L, R.drawable.img_garment_casual, "DÉTACH."),
        g("studio_casual_kilo", "Studio • Lavage au kilo (pack)", GarmentGalleryCategory.STUDIO, GarmentSilhouette.STUDIO_PHOTO, 0xFF059669, 0xFF047857, 0xFFD1FAE5, GarmentPattern.SOLID, "studio lavage au kilo kg", 1500L, R.drawable.img_garment_casual, "AU KG"),
        g("studio_maison_linge", "Photo Studio • Linge de maison", GarmentGalleryCategory.STUDIO, GarmentSilhouette.STUDIO_PHOTO, 0xFF0891B2, 0xFF0E7490, 0xFFCFFAFE, GarmentPattern.SOLID, "studio linge maison draps", 1500L, R.drawable.img_garment_linen, "MAISON"),
        g("studio_maison_couette", "Studio • Couette anti-acariens", GarmentGalleryCategory.STUDIO, GarmentSilhouette.STUDIO_PHOTO, 0xFF0D9488, 0xFF115E59, 0xFFCCFBF1, GarmentPattern.SOLID, "studio couette anti acariens", 3500L, R.drawable.img_garment_linen, "HYGIÈNE"),
        g("studio_maison_hotel", "Studio • Forfait Hôtellerie Pro", GarmentGalleryCategory.STUDIO, GarmentSilhouette.STUDIO_PHOTO, 0xFF334155, 0xFF1E293B, 0xFFE2E8F0, GarmentPattern.SOLID, "studio hotel pro forfait", 2500L, R.drawable.img_garment_linen, "PRO B2B"),
        g("studio_maison_blanchiment", "Studio • Blanchiment éclat", GarmentGalleryCategory.STUDIO, GarmentSilhouette.STUDIO_PHOTO, 0xFF2563EB, 0xFF1D4ED8, 0xFFFFFFFF, GarmentPattern.SOLID, "studio blanchiment blanc eclat", 1200L, R.drawable.img_garment_linen, "BLANC+")
    )

    private val byIdMap: Map<String, GarmentVisualAsset> = allAssets.associateBy { it.id }

    fun byId(id: String?): GarmentVisualAsset? = id?.trim()?.takeIf { it.isNotEmpty() }?.let { byIdMap[it] }

    fun byCategory(category: GarmentGalleryCategory): List<GarmentVisualAsset> =
        allAssets.filter { it.category == category }

    fun search(query: String, category: GarmentGalleryCategory? = null): List<GarmentVisualAsset> {
        val base = if (category == null) allAssets else allAssets.filter { it.category == category }
        val q = query.trim().lowercase(Locale.FRANCE)
        if (q.isBlank()) return base
        val terms = q.split(Regex("\\s+")).filter { it.isNotBlank() }
        return base.filter { item ->
            val haystack = "${item.labelFr} ${item.category.labelFr} ${item.keywords} ${item.id}".lowercase(Locale.FRANCE)
            terms.all { term -> haystack.contains(term) }
        }
    }

    fun smartMatch(name: String, category: String = ""): GarmentVisualAsset {
        val q = "$name $category".lowercase(Locale.FRANCE)
        return when {
            q.contains("boubou") || q.contains("bazin") -> byId("trad_boubou_blanc_or")
            q.contains("pagne") || q.contains("wax") -> byId("trad_pagne_wax_soleil")
            q.contains("caftan") -> byId("trad_caftan_blanc")
            q.contains("smoking") -> byId("cost_smoking")
            q.contains("costume") -> byId("cost_2p_noir")
            q.contains("blazer") || q.contains("veste") -> byId("cost_blazer_marine")
            q.contains("manteau") || q.contains("trench") -> byId("cost_manteau_laine")
            q.contains("doudoune") -> byId("cost_doudoune_noire")
            q.contains("mariée") || q.contains("mariee") -> byId("robe_mariee_blanche")
            q.contains("robe") -> byId("robe_soiree_rouge")
            q.contains("jupe") -> byId("bas_jupe_plissee")
            q.contains("jean") -> byId("bas_jean_brut")
            q.contains("pantalon") -> byId("bas_pantalon_costume_noir")
            q.contains("short") -> byId("bas_short_beige")
            q.contains("polo") -> byId("haut_polo_marine")
            q.contains("t-shirt") || q.contains("tshirt") -> byId("haut_tshirt_blanc")
            q.contains("pull") || q.contains("sweat") -> byId("haut_pull_cachemire")
            q.contains("couette") -> byId("maison_couette_2p")
            q.contains("drap") -> byId("maison_drap_blanc")
            q.contains("serviette") -> byId("maison_serviette_bain")
            q.contains("rideau") -> byId("maison_rideau_occultant")
            q.contains("nappe") -> byId("maison_nappe_blanche")
            q.contains("basket") || q.contains("chaussure") -> byId("sac_baskets_blanches")
            q.contains("sac") || q.contains("valise") -> byId("sac_main_cuir")
            q.contains("cravate") -> byId("acc_cravate_soie")
            q.contains("blouse") -> byId("pro_blouse_medecin")
            q.contains("toge") -> byId("pro_toge_avocat")
            else -> byId("haut_chemise_blanche")
        } ?: allAssets.first()
    }
}
