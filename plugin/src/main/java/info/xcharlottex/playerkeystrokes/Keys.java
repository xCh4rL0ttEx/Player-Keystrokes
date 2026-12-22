package info.xcharlottex.playerkeystrokes;

/** What one player is pressing right now. */
record Keys(boolean forward, boolean back, boolean left, boolean right,
            boolean jump, boolean sneak, boolean sprint,
            boolean leftClick, boolean rightClick, int leftCps, int rightCps) {

    static final Keys NONE = new Keys(false, false, false, false, false, false, false, false, false, 0, 0);
}
