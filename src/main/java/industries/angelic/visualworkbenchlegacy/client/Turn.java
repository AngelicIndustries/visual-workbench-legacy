package industries.angelic.visualworkbenchlegacy.client;

final class Turn {

    private int target;
    private float start;
    private float distance;
    private int elapsed = 20;

    void tick() {
        if (elapsed < 20) elapsed++;
    }

    void face(double dx, double dz) {
        int direction = Math.abs(dx) > Math.abs(dz) ? (dx > 0 ? 90 : 270) : (dz >= 0 ? 0 : 180);
        if (target == direction) return;
        start = angle(0) % 360;
        target = direction;
        distance = (target - start) % 360;
        if (distance > 180) distance -= 360;
        if (distance < -180) distance += 360;
        elapsed = 0;
    }

    float angle(float partial) {
        if (elapsed >= 20) return target;
        float remaining = 1 - (elapsed + partial) / 20;
        return start + distance * (1 - remaining * remaining);
    }
}
