package model.card;

// คลาสการ์ดตัวเลข สืบทอดจาก Card
public class NumberCard extends Card {
    private final int number;

    // เพิ่ม Enum สำหรับสถานะพิเศษของการ์ด
    public enum SpecialAbility {
        NONE, LOCK_UNDO, NO_WILD
    }

    private final SpecialAbility ability;

    public NumberCard(CardColor color, int number) {
        super(color);
        this.number = number;
        this.ability = SpecialAbility.NONE;
    }

    // Constructor รองรับการ์ดพิเศษ
    public NumberCard(CardColor color, int number, SpecialAbility ability) {
        super(color);
        this.number = number;
        this.ability = ability;
    }

    public int getNumber() { return number; }
    public SpecialAbility getAbility() { return ability; }

    @Override
    public boolean match(Card otherCard) {
        if (otherCard instanceof NumberCard) {
            NumberCard target = (NumberCard) otherCard;
            boolean isColorMatch = (this.color == target.color) ||
                    (this.color == CardColor.WILD) ||
                    (target.color == CardColor.WILD);

            return isColorMatch || this.number == target.number;
        }
        return false;
    }

    @Override
    public String getDisplayText() {
        String text = String.valueOf(number);
        // เพิ่มสัญลักษณ์พิเศษ (เดี๋ยวคุณไปใส่ภาพทับได้ แต่ใส่ Text ไว้กันเหนียว)
        if (ability == SpecialAbility.LOCK_UNDO) text = "🔒\n" + text;
        if (ability == SpecialAbility.NO_WILD) text = "🚫🌈\n" + text;
        return text;
    }

    @Override
    public String getStyle() {
        // เปลี่ยนมาใช้ภาพพื้นหลังแทนสีทึบ (ต้องมีไฟล์ภาพใน resources/images/)
        String bgImage = "";
        String textColor = "white";

        switch (color) {
            case RED: bgImage = "url('/images/card_bg_red.png')"; break;
            case BLUE: bgImage = "url('/images/card_bg_blue.png')"; break;
            case GREEN: bgImage = "url('/images/card_bg_green.png')"; break;
            case YELLOW: bgImage = "url('/images/card_bg_yellow.png')"; break;
            case WILD:
                bgImage = "url('/images/card_bg_wild.png')";
                textColor = "black";
                break;
            default: bgImage = "none";
        }

        // ถ้าไฟล์ภาพยังไม่มี มันจะโล่งๆ ไปก่อน แนะนำให้รีบนำภาพมาใส่
        // ใช้พื้นหลัง fallback เป็นสีเดิมไว้ด้วยเผื่อภาพโหลดไม่ขึ้น
        String fallbackColor = getFallbackColor();

        return "-fx-background-color: " + fallbackColor + "; " +
                "-fx-background-image: " + bgImage + "; " +
                "-fx-background-size: cover; " +
                "-fx-background-position: center; " +
                "-fx-text-fill: " + textColor + "; " +
                "-fx-border-color: black; -fx-border-width: 2px; -fx-border-radius: 5px; -fx-background-radius: 5px; " +
                "-fx-font-weight: bold; -fx-font-size: 16px; -fx-alignment: center;";
    }

    private String getFallbackColor() {
        switch (color) {
            case RED: return "#ff4d4d";
            case BLUE: return "#4da6ff";
            case GREEN: return "#4dff4d";
            case YELLOW: return "#ffff4d";
            case WILD: return "#d9d9d9";
            default: return "#ffffff";
        }
    }
}