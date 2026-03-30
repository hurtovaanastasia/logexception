import java.io.*;
import java.util.*;

// Собственное исключение для недостаточного количества партий
class NotEnoughBatchesException extends Exception {
    public NotEnoughBatchesException(String message) {
        super(message);
    }
}

// Собственное исключение для некорректных данных
class InvalidDataException extends Exception {
    public InvalidDataException(String message) {
        super(message);
    }

    public InvalidDataException(String message, Throwable cause) {
        super(message, cause);
    }
}

public class Main {
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        Debugger.reset();
        Debugger.enter("main", (Object[]) args);

        System.out.println("ЗАДАЧА 26: ЗАКУПКА ИЗДЕЛИЙ");
        System.out.println("Включить режим отладки? (да/нет):");
        String debugChoice = scanner.nextLine();
        Debugger.setEnabled(debugChoice.equalsIgnoreCase("да"));

        Debugger.breakpoint("Старт решения задачи 26");

        try {
            Debugger.enter("чтение и обработка файла");
            processFromFile("src/26.txt");
            Debugger.exit("чтение и обработка файла", "завершено");

        } catch (NotEnoughBatchesException e) {
            System.out.println("Ошибка: " + e.getMessage());
            Debugger.watch("исключение NotEnoughBatchesException", e.getMessage());
            Debugger.breakpoint("Перехвачено исключение NotEnoughBatchesException");
        } catch (InvalidDataException e) {
            System.out.println("Ошибка данных: " + e.getMessage());
            Debugger.watch("исключение InvalidDataException", e.getMessage());
            Debugger.breakpoint("Перехвачено исключение InvalidDataException");
        } catch (FileNotFoundException e) {
            System.out.println("Файл не найден: " + e.getMessage());
            Debugger.watch("исключение FileNotFoundException", e.getMessage());
            Debugger.breakpoint("Перехвачено исключение FileNotFoundException");
        } catch (IOException e) {
            System.out.println("Ошибка ввода-вывода: " + e.getMessage());
            Debugger.watch("исключение IOException", e.getMessage());
            Debugger.breakpoint("Перехвачено исключение IOException");
            e.printStackTrace();
        } catch (Exception e) {
            System.out.println("Непредвиденная ошибка: " + e.getMessage());
            Debugger.watch("непредвиденное исключение", e);
            e.printStackTrace();
        }

        Debugger.breakpoint("Конец решения задачи 26");
        Debugger.exit("main", "завершено");
        scanner.close();
    }

    // Чтение и обработка данных из файла
    private static void processFromFile(String filename) throws IOException, NotEnoughBatchesException, InvalidDataException {
        Debugger.enter("processFromFile", filename);

        Debugger.breakpoint("Начало чтения файла");

        FileData fileData = readInputFile(filename);

        Debugger.watch("прочитано N", fileData.N);
        Debugger.watch("прочитано M", fileData.M);
        Debugger.watch("количество партий", fileData.batches.size());

        Debugger.breakpoint("Файл прочитан, начинается обработка");

        Result result = solve(fileData.N, fileData.M, fileData.batches);

        Debugger.breakpoint("Получен результат");
        System.out.println("\nРЕЗУЛЬТАТ");
        System.out.println("Куплено изделий B: " + result.countB);
        System.out.println("Остаток денег: " + result.remainingMoney);

        System.out.println("\nОТВЕТ:");
        System.out.println(result.countB + " " + result.remainingMoney);

        Debugger.exit("processFromFile", result);
    }

    private static Result solve(int N, int M, List<Batch> batches) throws NotEnoughBatchesException, InvalidDataException {
        Debugger.enter("solve", "N=" + N + ", M=" + M);

        Debugger.watch("количество партий", batches.size());
        Debugger.check(batches.size() <= N, "Количество партий не должно превышать N");

        if (batches.isEmpty()) {
            throw new NotEnoughBatchesException("Список партий пуст");
        }

        // Разделение партий по типу
        Debugger.enter("разделение партий по типу");
        List<Batch> batchesA = new ArrayList<>();
        List<Batch> batchesB = new ArrayList<>();

        for (Batch batch : batches) {
            if (batch.type == 'A') {
                batchesA.add(batch);
                Debugger.watch("добавлена партия A", batch);
            } else if (batch.type == 'B') {
                batchesB.add(batch);
                Debugger.watch("добавлена партия B", batch);
            } else {
                throw new InvalidDataException("Неизвестный тип изделия: " + batch.type);
            }
        }

        Debugger.watch("партий A", batchesA.size());
        Debugger.watch("партий B", batchesB.size());
        Debugger.exit("разделение партий по типу", "A=" + batchesA.size() + ", B=" + batchesB.size());

        if (batchesA.isEmpty()) {
            throw new NotEnoughBatchesException("Нет партий изделий типа A для закупки");
        }

        // Сортировка по цене (по возрастанию)
        Debugger.enter("сортировка партий");

        Debugger.watch("партии A до сортировки", batchesA);
        batchesA.sort(Comparator.comparingInt(b -> b.price));
        Debugger.watch("партии A после сортировки", batchesA);

        Debugger.watch("партии B до сортировки", batchesB);
        batchesB.sort(Comparator.comparingInt(b -> b.price));
        Debugger.watch("партии B после сортировки", batchesB);

        Debugger.exit("сортировка партий", "отсортировано");

        // Закупка изделий
        Debugger.enter("закупка A");
        int remainingMoney = M;
        int totalBoughtA = 0;

        for (int i = 0; i < batchesA.size(); i++) {
            Batch batch = batchesA.get(i);
            Debugger.watch("партия A #" + (i+1), batch.price + " руб. x " + batch.quantity);
            Debugger.watch("остаток денег до закупки", remainingMoney);

            int maxCanBuy = Math.min(batch.quantity, remainingMoney / batch.price);
            Debugger.watch("максимум можно купить", maxCanBuy);

            if (maxCanBuy > 0) {
                int cost = maxCanBuy * batch.price;
                remainingMoney -= cost;
                totalBoughtA += maxCanBuy;

                Debugger.watch("куплено A", maxCanBuy + " шт. на " + cost + " руб.");
                Debugger.watch("остаток после закупки A", remainingMoney);
                Debugger.watch("всего куплено A", totalBoughtA);
            } else {
                Debugger.watch("остановка закупки A", "недостаточно средств");
                break;
            }
        }

        Debugger.watch("итого закуплено A", totalBoughtA);
        Debugger.watch("остаток после закупки A", remainingMoney);
        Debugger.exit("закупка A", "куплено=" + totalBoughtA + ", остаток=" + remainingMoney);

        Debugger.enter("закупка B");
        int totalBoughtB = 0;

        if (remainingMoney > 0) {
            for (int i = 0; i < batchesB.size(); i++) {
                Batch batch = batchesB.get(i);
                Debugger.watch("партия B #" + (i+1), batch.price + " руб. x " + batch.quantity);
                Debugger.watch("остаток денег до закупки B", remainingMoney);

                int maxCanBuy = Math.min(batch.quantity, remainingMoney / batch.price);
                Debugger.watch("максимум можно купить B", maxCanBuy);

                if (maxCanBuy > 0) {
                    int cost = maxCanBuy * batch.price;
                    remainingMoney -= cost;
                    totalBoughtB += maxCanBuy;

                    Debugger.watch("куплено B", maxCanBuy + " шт. на " + cost + " руб.");
                    Debugger.watch("остаток после закупки B", remainingMoney);
                    Debugger.watch("всего куплено B", totalBoughtB);
                } else {
                    Debugger.watch("остановка закупки B", "недостаточно средств");
                    break;
                }
            }
        } else {
            Debugger.watch("закупка B", "деньги закончились");
        }

        Debugger.watch("итого закуплено B", totalBoughtB);
        Debugger.watch("конечный остаток", remainingMoney);
        Debugger.exit("закупка B", "куплено=" + totalBoughtB + ", остаток=" + remainingMoney);

        Debugger.check(totalBoughtB >= 0, "Количество B не может быть отрицательным");
        Debugger.check(remainingMoney >= 0, "Остаток не может быть отрицательным");

        Result result = new Result(totalBoughtB, remainingMoney);
        Debugger.exit("solve", result);

        return result;
    }

    // Метод для чтения входного файла
    private static FileData readInputFile(String filename) throws IOException, InvalidDataException {
        Debugger.enter("readInputFile", filename);

        List<Batch> batches = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            String firstLine = br.readLine();
            Debugger.watch("первая строка", firstLine);

            if (firstLine == null || firstLine.trim().isEmpty()) {
                throw new InvalidDataException("Файл пуст");
            }

            String[] firstLineParts = firstLine.trim().split(" ");
            if (firstLineParts.length < 2) {
                throw new InvalidDataException("Первая строка должна содержать N и M");
            }

            int N = Integer.parseInt(firstLineParts[0]);
            int M = Integer.parseInt(firstLineParts[1]);

            Debugger.watch("N", N);
            Debugger.watch("M", M);

            if (N <= 0) {
                throw new InvalidDataException("N должно быть положительным числом, получено: " + N);
            }
            if (M <= 0) {
                throw new InvalidDataException("M должно быть положительным числом, получено: " + M);
            }

            int lineCount = 0;
            String line;
            while ((line = br.readLine()) != null && lineCount < N) {
                line = line.trim();
                if (line.isEmpty()) continue;

                Debugger.watch("строка " + (lineCount + 2), line);

                String[] parts = line.split(" ");
                if (parts.length != 3) {
                    throw new InvalidDataException(
                            String.format("Строка %d содержит %d полей, ожидалось 3",
                                    lineCount + 2, parts.length));
                }

                try {
                    int price = Integer.parseInt(parts[0]);
                    int quantity = Integer.parseInt(parts[1]);
                    char type = parts[2].charAt(0);

                    Debugger.watch("парсинг", String.format("price=%d, quantity=%d, type=%c", price, quantity, type));

                    if (price <= 0) {
                        throw new InvalidDataException(
                                String.format("Цена должна быть положительной, получено: %d", price));
                    }
                    if (quantity <= 0) {
                        throw new InvalidDataException(
                                String.format("Количество должно быть положительным, получено: %d", quantity));
                    }
                    if (type != 'A' && type != 'B') {
                        throw new InvalidDataException(
                                String.format("Тип должен быть A или B, получено: %c", type));
                    }

                    batches.add(new Batch(price, quantity, type));
                    lineCount++;

                } catch (NumberFormatException e) {
                    throw new InvalidDataException(
                            String.format("Ошибка парсинга чисел в строке: %s", line), e);
                }
            }

            Debugger.check(lineCount == N, "Количество прочитанных партий должно совпадать с N");

            if (lineCount < N) {
                Debugger.watch("предупреждение", "Указано N=" + N + ", но прочитано только " + lineCount + " партий");
            }

            Debugger.watch("всего прочитано партий", batches.size());

            FileData result = new FileData(N, M, batches);
            Debugger.exit("readInputFile", "N=" + N + ", M=" + M + ", партий=" + batches.size());
            return result;
        }
    }
    // Класс для хранения результата
    static class Result {
        int countB;
        int remainingMoney;

        Result(int countB, int remainingMoney) {
            this.countB = countB;
            this.remainingMoney = remainingMoney;
        }

        @Override
        public String toString() {
            return countB + " " + remainingMoney;
        }
    }

    // Класс для хранения данных из файла
    static class FileData {
        int N;
        int M;
        List<Batch> batches;

        FileData(int N, int M, List<Batch> batches) {
            this.N = N;
            this.M = M;
            this.batches = batches;
        }
    }
}