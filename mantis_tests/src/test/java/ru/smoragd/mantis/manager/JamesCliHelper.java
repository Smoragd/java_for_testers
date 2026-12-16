package ru.smoragd.mantis.manager;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.io.CircularOutputStream;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class JamesCliHelper extends HelperBase {
    public JamesCliHelper(ApplicationManager manager) {
        super(manager);
    }

//класс CommandLine удалён в Selenium 4.34, поэтому используется ProcessBuilder
/*ТАКОЙ КОД БОЛЬШЕ НЕ РАБОТАЕТ:    public void addUser(String email, String password) {
        CommandLine cmd =
                new CommandLine("java", "-cp", "\"james-server-jpa-app.lib/*\"", "org.apache.james.cli.ServerCmd",
                        "AddUser", email, password);
        cmd.setWorkingDirectory(manager.property("james.workingDir"));
        CircularOutputStream out = new CircularOutputStream();
        cmd.copyOutputTo(out);
        cmd.execute();
        cmd.waitFor();
        System.out.println(out);
    }*/

    public void addUser(String email, String password) {
        //ProcessBuilder - стандартный класс Java для запуска внешних процессов.
        // Он не запускает процесс сразу — только готовит команду
        ProcessBuilder pb = new ProcessBuilder(
                //команда, как мы бы отпарвляли в консоли
                "java", "-cp", "james-server-jpa-app.lib/*", "org.apache.james.cli.ServerCmd",
                "AddUser", email, password);

        //Рабочая директория — папка James (из property)
        pb.directory(new File(manager.property("james.workingDir")));

        //Настройка вывода. По умолчанию ошибки (stderr) и обычный вывод (stdout) идут в разные потоки.
        // redirectErrorStream(true) объединяет их в один поток, чтобы не потерять ошибки
        // (они попадут в общий вывод, а не в отдельный поток, который можно не прочитать).
        pb.redirectErrorStream(true);
        try {
            //стартует команду - CLI выполняется (подключается к James, создаёт пользователя).
            Process process = pb.start();
            //читаем вывод процесса в строку и печатаем
            String output = new String(process.getInputStream().readAllBytes());
            System.out.println(output);
            //Ожидание завершения. waitFor() блокирует текущий поток (тест), пока внешний процесс не завершится.
            process.waitFor();
        }
        //Обработка исключений. start() может бросить IOException (например, программа java не найдена),
        // а waitFor() — InterruptedException (поток прервали).
        // Ловим оба типа (multicatch через |) и оборачиваем в RuntimeException.
        catch (IOException | InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    public List<String> listUsers() {
        ProcessBuilder pb = new ProcessBuilder(
                "java", "-cp", "james-server-jpa-app.lib/*", "org.apache.james.cli.ServerCmd",
                "ListUsers");
        pb.directory(new File(manager.property("james.workingDir")));
        pb.redirectErrorStream(true);
        try {
            Process process = pb.start();
            String output = new String(process.getInputStream().readAllBytes());
            process.waitFor();

            // Разбиваем вывод по строкам и фильтруем служебные строки
            return Arrays.stream(output.split("\\R"))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .filter(s -> !s.startsWith("ListUsers command"))
                    .collect(Collectors.toList());
        } catch (IOException | InterruptedException e) {
            throw new RuntimeException(e);
        }
    }
}

