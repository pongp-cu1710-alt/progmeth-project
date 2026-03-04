package model.engine;

import model.card.CardColor;
import model.card.NumberCard;
import model.player.Player;
import model.operator.Operator;

import java.util.ArrayList;
import java.util.List;

public class GameEngine {
    private Player player1;
    private Player player2;
    private Player currentPlayer;

    private NumberCard targetCard;
    private List<Object> expressionList;

    public boolean ruleAllowPlusMinusOne = false;
    public boolean ruleAllowSameParity = false;
    public boolean useMathematicalOrder = false;

    // สถานะเอฟเฟกต์ของการ์ดพิเศษ
    private boolean isUndoLocked = false;
    private boolean isWildBanned = false;

    public GameEngine(Player p1, Player p2, int initialCardsCount) {
        this.player1 = p1;
        this.player2 = p2;
        this.currentPlayer = p1;
        this.expressionList = new ArrayList<>();

        for (int i = 0; i < initialCardsCount; i++) {
            p1.addCard(generateRandomCard());
            p2.addCard(generateRandomCard());
        }
        this.targetCard = generateRandomCard();
    }

    public NumberCard generateRandomCard() {
        CardColor color;
        NumberCard.SpecialAbility ability = NumberCard.SpecialAbility.NONE;

        if (Math.random() < 0.20) {
            color = CardColor.WILD;
        } else {
            CardColor[] normalColors = {CardColor.RED, CardColor.BLUE, CardColor.GREEN, CardColor.YELLOW};
            color = normalColors[(int) (Math.random() * normalColors.length)];

            // สุ่มเกิดการ์ดพิเศษ (เฉพาะการ์ดสีปกติ) โอกาส 15%
            double randSpecial = Math.random();
            if (randSpecial < 0.075) {
                ability = NumberCard.SpecialAbility.LOCK_UNDO;
            } else if (randSpecial < 0.15) {
                ability = NumberCard.SpecialAbility.NO_WILD;
            }
        }
        int num = (int) (Math.random() * 9) + 1;
        return new NumberCard(color, num, ability);
    }

    public Player getCurrentPlayer() { return currentPlayer; }
    public Player getPlayer1() { return player1; }
    public Player getPlayer2() { return player2; }
    public NumberCard getTargetCard() { return targetCard; }
    public List<Object> getExpressionList() { return expressionList; }

    // Getter สำหรับ UI ตรวจสอบว่าโดนแบนอะไรอยู่ไหม
    public boolean isCurrentUndoLocked() { return isUndoLocked; }
    public boolean isCurrentWildBanned() { return isWildBanned; }

    public void setTargetCard(NumberCard newTarget) {
        this.targetCard = newTarget;
    }

    public void switchTurn() {
        currentPlayer = (currentPlayer == player1) ? player2 : player1;
    }

    private boolean checkFlexibleMatch(NumberCard playCard, NumberCard target) {
        if (playCard.match(target)) return true;

        boolean isColorMatch = (playCard.getColor() == target.getColor()) ||
                (playCard.getColor() == CardColor.WILD) ||
                (target.getColor() == CardColor.WILD);

        if (isColorMatch) {
            if (ruleAllowPlusMinusOne) {
                if (Math.abs(playCard.getNumber() - target.getNumber()) <= 1) return true;
            }
            if (ruleAllowSameParity) {
                if (playCard.getNumber() % 2 == target.getNumber() % 2) return true;
            }
        }
        return false;
    }

    public boolean canPlayCard(NumberCard card) {
        if (expressionList.size() >= 19) return false;

        // กฎ: ถ้าฝ่ายตรงข้ามลง No Wild ห้ามลงการ์ดสีรุ้ง
        if (isWildBanned && card.getColor() == CardColor.WILD) return false;

        if (expressionList.isEmpty()) {
            return checkFlexibleMatch(card, targetCard);
        }

        Object lastItem = expressionList.get(expressionList.size() - 1);
        if (lastItem instanceof Operator) {
            NumberCard previousCard = (NumberCard) expressionList.get(expressionList.size() - 2);
            return checkFlexibleMatch(card, previousCard);
        }

        return false;
    }

    public boolean canPlayOperator() {
        if (expressionList.isEmpty()) return false;
        if (expressionList.size() >= 19) return false;
        Object lastItem = expressionList.get(expressionList.size() - 1);
        return lastItem instanceof NumberCard;
    }

    public boolean canReplaceOperator() {
        if (expressionList.isEmpty()) return false;
        return expressionList.get(expressionList.size() - 1) instanceof Operator;
    }

    public void replaceLastOperator(Operator op) {
        if (canReplaceOperator()) {
            expressionList.set(expressionList.size() - 1, op);
        }
    }

    public double calculateCurrentResult() {
        if (expressionList.isEmpty()) return 0;

        if (!useMathematicalOrder) {
            double result = ((NumberCard) expressionList.get(0)).getNumber();
            for (int i = 1; i < expressionList.size(); i += 2) {
                if (i + 1 < expressionList.size()) {
                    Operator op = (Operator) expressionList.get(i);
                    NumberCard nextCard = (NumberCard) expressionList.get(i + 1);
                    result = op.apply(result, nextCard.getNumber());
                }
            }
            return result;
        } else {
            List<Double> values = new ArrayList<>();
            List<Operator> ops = new ArrayList<>();

            for (Object item : expressionList) {
                if (item instanceof NumberCard) {
                    values.add((double) ((NumberCard) item).getNumber());
                } else if (item instanceof Operator) {
                    ops.add((Operator) item);
                }
            }

            if (ops.size() >= values.size() && !ops.isEmpty()) {
                ops.remove(ops.size() - 1);
            }

            for (int i = 0; i < ops.size(); i++) {
                Operator op = ops.get(i);
                String sym = op.getSymbol();
                if (sym.equals("×") || sym.equals("÷")) {
                    double left = values.get(i);
                    double right = values.get(i + 1);
                    double res = op.apply(left, right);
                    values.set(i, res);
                    values.remove(i + 1);
                    ops.remove(i);
                    i--;
                }
            }

            for (int i = 0; i < ops.size(); i++) {
                Operator op = ops.get(i);
                double left = values.get(i);
                double right = values.get(i + 1);
                double res = op.apply(left, right);
                values.set(i, res);
                values.remove(i + 1);
                ops.remove(i);
                i--;
            }

            return values.isEmpty() ? 0 : values.get(0);
        }
    }

    public boolean submitExpression() {
        if (expressionList.isEmpty()) return false;
        if (expressionList.get(expressionList.size() - 1) instanceof Operator) return false;

        double result = calculateCurrentResult();
        if (result == targetCard.getNumber()) {

            // เช็คว่าในสมการนี้มีการ์ดพิเศษไหม เพื่อส่งผลถึงเทิร์นหน้า
            boolean applyLockUndo = false;
            boolean applyNoWild = false;

            for (Object item : expressionList) {
                if (item instanceof NumberCard) {
                    NumberCard nc = (NumberCard) item;
                    if (nc.getAbility() == NumberCard.SpecialAbility.LOCK_UNDO) applyLockUndo = true;
                    if (nc.getAbility() == NumberCard.SpecialAbility.NO_WILD) applyNoWild = true;
                }
            }

            targetCard = (NumberCard) expressionList.get(expressionList.size() - 1);
            expressionList.clear();
            switchTurn();

            // ใช้ Effect กับผู้เล่นคนถัดไป
            isUndoLocked = applyLockUndo;
            isWildBanned = applyNoWild;

            return true;
        }
        return false;
    }

    public void undoFromIndex(int index) {
        if (isUndoLocked) return; // ถ้าโดนล็อค ห้ามดึงกลับ
        for (int i = expressionList.size() - 1; i >= index; i--) {
            Object item = expressionList.remove(i);
            if (item instanceof NumberCard) {
                currentPlayer.addCard((NumberCard) item);
            }
        }
    }

    public void timeOut() {
        // เคลียร์ Effect ตอนหมดเวลาหรือ Skip
        isUndoLocked = false;
        isWildBanned = false;

        undoFromIndex(0);
        currentPlayer.addCard(generateRandomCard());
        switchTurn();
    }
}