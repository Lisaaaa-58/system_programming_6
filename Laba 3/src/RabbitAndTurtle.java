import java.util.Random;

class AnimalThread extends Thread {
    private String animalName;
    private int distance;
    private boolean isRunning;
    private Random random;
    private int speedBoostChance;
    private int speedBoostDuration;
    private int currentBoost;
    private boolean isBoosted;

    public AnimalThread(String name, int priority, int boostChance) {
        this.animalName = name;
        this.distance = 0;
        this.isRunning = true;
        this.random = new Random();
        this.speedBoostChance = boostChance;
        this.speedBoostDuration = 0;
        this.currentBoost = 0;
        this.isBoosted = false;
        this.setPriority(priority);
        this.setName(name);
    }

    @Override
    public void run() {
        System.out.println(animalName + " начинает гонку! Приоритет: " + getPriority() +
                ", шанс на ускорение: " + speedBoostChance + "%");

        while (isRunning && distance < 100) {
            checkForSpeedBoost();

            int steps = isBoosted ? 2 : 1;
            distance += steps;

            try {
                int baseDelay = isBoosted ? 30 : 50;
                int randomDelay = random.nextInt(20);
                sleep(baseDelay - (getPriority() * 3) + randomDelay);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }

            if (isBoosted) {
                currentBoost--;
                if (currentBoost <= 0) {
                    isBoosted = false;
                    System.out.println(animalName + " замедляется до обычной скорости");
                }
            }

            if (distance % 10 == 0) {
                String boostInfo = isBoosted ? " УСКОРЕНИЕ" : "";
                System.out.println(animalName + " преодолел(а) " + distance + " метров" + boostInfo);
            }

            if (random.nextInt(100) < 5) {
                try {
                    sleep(random.nextInt(100) + 50);
                    System.out.println(animalName + " немного замедлился(ась)");
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }

        if (distance >= 100) {
            System.out.println(animalName + " финишировал(а) первым(ой)!");
        }
    }

    private void checkForSpeedBoost() {
        if (!isBoosted && random.nextInt(100) < speedBoostChance) {
            isBoosted = true;
            speedBoostDuration = random.nextInt(5) + 3;
            currentBoost = speedBoostDuration;
            System.out.println(animalName + " получает ускорение на " + speedBoostDuration + " шагов!");
        }
    }

    public int getDistance() {
        return distance;
    }

    public void stopRunning() {
        this.isRunning = false;
    }

    public boolean isBoosted() {
        return isBoosted;
    }
}

public class RabbitAndTurtle {
    public static void main(String[] args) {
        System.out.println("Начало гонки Черепахи и Кролика!");
        System.out.println("=".repeat(60));

        Random random = new Random();

        AnimalThread turtle = new AnimalThread("Черепаха", Thread.NORM_PRIORITY, 15);
        AnimalThread rabbit = new AnimalThread("Кролик", Thread.NORM_PRIORITY, 25);

        turtle.start();
        rabbit.start();

        monitorAndAdjustPriorities(turtle, rabbit, random);

        try {
            turtle.join();
            rabbit.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        System.out.println("=".repeat(60));
        System.out.println("Гонка завершена!");
        printFinalResults(turtle, rabbit);
    }

    private static void monitorAndAdjustPriorities(AnimalThread turtle, AnimalThread rabbit, Random random) {
        Thread monitorThread = new Thread(() -> {
            int checkCount = 0;

            while (turtle.isAlive() && rabbit.isAlive()) {
                int turtleDistance = turtle.getDistance();
                int rabbitDistance = rabbit.getDistance();

                if (checkCount % 3 == 0) {
                    printRaceStatus(turtle, rabbit, turtleDistance, rabbitDistance);
                }

                adjustPriorities(turtle, rabbit, turtleDistance, rabbitDistance, random);

                if (random.nextInt(100) < 10) {
                    triggerRandomEvent(turtle, rabbit, random);
                }

                try {
                    Thread.sleep(300);
                } catch (InterruptedException e) {
                    break;
                }

                checkCount++;

                if (turtleDistance >= 100 || rabbitDistance >= 100) {
                    turtle.stopRunning();
                    rabbit.stopRunning();
                    break;
                }
            }
        });

        monitorThread.setDaemon(true);
        monitorThread.start();
    }

    private static void printRaceStatus(AnimalThread turtle, AnimalThread rabbit,
                                        int turtleDist, int rabbitDist) {
        String turtleBoost = turtle.isBoosted() ? "*" : "";
        String rabbitBoost = rabbit.isBoosted() ? "*" : "";

        System.out.printf("Положение: Черепаха%s - %dм, Кролик%s - %dм | Разница: %dм%n",
                turtleBoost, turtleDist, rabbitBoost, rabbitDist,
                Math.abs(turtleDist - rabbitDist));

        int turtlePos = Math.min(turtleDist / 5, 20);
        int rabbitPos = Math.min(rabbitDist / 5, 20);
    }

    private static void adjustPriorities(AnimalThread turtle, AnimalThread rabbit,
                                         int turtleDist, int rabbitDist, Random random) {
        int difference = rabbitDist - turtleDist;

        if (difference > 40) {
            turtle.setPriority(Thread.MAX_PRIORITY);
            rabbit.setPriority(Thread.MIN_PRIORITY);
            System.out.println("Черепаха получает максимальный приоритет!");
        } else if (difference < -30) {
            rabbit.setPriority(Thread.MAX_PRIORITY);
            turtle.setPriority(Thread.MIN_PRIORITY);
            System.out.println("Кролик получает максимальный приоритет!");
        } else if (Math.abs(difference) < 15) {
            turtle.setPriority(Thread.NORM_PRIORITY);
            rabbit.setPriority(Thread.NORM_PRIORITY);
        }
    }

    private static void triggerRandomEvent(AnimalThread turtle, AnimalThread rabbit, Random random) {
        if (random.nextBoolean()) {
            turtle.setPriority(random.nextInt(10) + 1);
            rabbit.setPriority(random.nextInt(10) + 1);
        }
    }

    private static void printFinalResults(AnimalThread turtle, AnimalThread rabbit) {
        int turtleDistance = turtle.getDistance();
        int rabbitDistance = rabbit.getDistance();

        System.out.println("\nФИНАЛЬНЫЕ РЕЗУЛЬТАТЫ:");
        System.out.println("Черепаха: " + turtleDistance + " метров");
        System.out.println("Кролик: " + rabbitDistance + " метров");

        if (turtleDistance > rabbitDistance) {
            System.out.println("ПОБЕДИТЕЛЬ: ЧЕРЕПАХА!");
        } else if (rabbitDistance > turtleDistance) {
            System.out.println("ПОБЕДИТЕЛЬ: КРОЛИК!");
        } else {
            System.out.println("НИЧЬЯ!");
        }
    }
}