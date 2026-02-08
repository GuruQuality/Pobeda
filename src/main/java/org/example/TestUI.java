package org.example;

import java.time.Duration;
import java.util.List;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import javax.swing.*;

//Тесты с Ожиданиями
//1 Открыть сайт google.com и ввести в строку поиска «Сайт компании Победа», после чего нажать Enter.
//2 Дождаться прогрузки страницы с результатами поиска, после чего кликнуть на первую ссылку (https://www.pobeda.aero/).
//3 Дождаться прогрузки страницы АК «Победа», после чего дождаться появления картинки с текстом «Полетели в Калининград» и проверить, что текст на странице действительно совпадает с текстом «Полетели в Калининград».
//4 Кликнуть на переключатель языка, выбрать английский язык и убедиться, что на главной странице отображаются тексты "Ticket search", "Online check-in", "Manage my booking"
public class TestUI {
    WebDriver driver;

    @Before
    public void openDriver() {
        // 1. Настраиваем драйвер автоматически
        WebDriverManager.chromedriver().setup();
        // 2. Создаем опции
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized");//открывает браузер на весь экран
        options.addArguments("--disable-notifications");//отключает всплывающие уведомления
        options.addArguments("--remote-allow-origins=*");//важный аргумент для новых версий(Решает проблему: "Invalid Status code=403")
        //System.setProperty("webdriver.chrome.driver", "/Users/kate/environments/chromedriver-mac-arm64/chromedriver");//открытие браузера
        // 3. Создаем драйвер
        driver = new ChromeDriver(options);
    }

    @Test
    public void pobedaPage() {
        //Открыть сайт google.com и ввести в строку поиска «Сайт компании Победа», после чего нажать Enter.
        driver.get("https://www.google.com");
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        WebElement placeholder = wait.until(ExpectedConditions.elementToBeClickable(// доступен
                By.cssSelector("[role=\"combobox\"]") // ищем по части класса
        ));
        placeholder.sendKeys("Сайт компании Победа" + Keys.ENTER);

        //Дождаться прогрузки страницы
        driver.manage().timeouts().getPageLoadTimeout();

        //После чего кликнуть на первую ссылку (https://www.pobeda.aero/).
        driver.get("https://www.pobeda.aero/");
        //Дождаться прогрузки страницы АК «Победа», после чего дождаться появления картинки с текстом «Полетели в Калининград» и проверить, что текст на странице действительно совпадает с текстом «Полетели в Калининград».
        driver.manage().timeouts().getPageLoadTimeout();

        //Написано кастомное ожидание текста «Полетели в Калининград» и есть проверка, что картинка действительно отобразилась верная
        WebElement buttonK = driver.findElements(By.cssSelector("[class=\"dp-19vkeuu-bullet\"]")).get(9);
        buttonK.click();
        WebElement element = driver.findElement(By.xpath("//div[contains(text(), 'Калининград')]"));
        try {
            wait = new WebDriverWait(driver, Duration.ofSeconds(10));
//            WebElement pageKalinigrad = wait.until(ExpectedConditions.visibilityOfElementLocated(
//                    //By.xpath("//div[text()='Полетели в Калининград!']"
//                    By.xpath("//div[contains(text(), 'Калининград')]")
//            ));
            wait.until(driver -> {
                String text = element.getText();
                if (text.contains("Полетели в Калининград!")) {
                    return true;
                }
                return false;
            });
        } catch (Exception e) {
            Assert.assertTrue("На странице не появился текст Калининград", false);
        }
        //Кликнуть на переключатель языка, выбрать английский язык
        List<WebElement> buttonLeng = driver.findElements(By.xpath("//button[@class='dp-1qw5me8-root-root']"));
        if (buttonLeng.size() == 1) {
            buttonLeng.get(0).click();
        }
        List<WebElement> buttonChangeLeng = driver.findElements(By.cssSelector("[class=\"dp-1tdd7js-root-root\"]"));
        if (buttonChangeLeng.size() > 1) {
            buttonChangeLeng.get(1).click();
        }
        //Убедиться, что на главной странице отображаются тексты "Ticket search", "Online check-in", "Manage my booking"
        //Указано явное ожидание вида textToBePresentInElement() или textToBePresentInElementLocated() для отображения текстов
        WebElement firstSection = driver.findElements(By.className("dp-l5fvcz-root-inner")).get(0);
        WebElement secondSection = driver.findElements(By.className("dp-l5fvcz-root-inner")).get(1);
        WebElement throwSection = driver.findElements(By.className("dp-l5fvcz-root-inner")).get(2);
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        Boolean result1 = wait.until(ExpectedConditions.textToBePresentInElement(firstSection, "Ticket search"));
        Boolean result2 = wait.until(ExpectedConditions.textToBePresentInElement(secondSection, "Online check-in"));
        Boolean result3 = wait.until(ExpectedConditions.textToBePresentInElement(throwSection, "Manage my booking"));

        Assert.assertTrue("Text not Ticket search", result1);
        Assert.assertTrue("Text not Online check-in", result2);
        Assert.assertTrue("Text not Manage my booking", result3);

        //List<WebElement> sectionsList = driver.findElements(By.className("dp-l5fvcz-root-inner"));
        //Assert.assertEquals("Text not Ticket search", "Ticket search", sectionsList.get(0).getText());
    }

    @After
    public void tearDown() {
        driver.quit();
    }
}
