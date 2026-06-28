package com.example.device.ui;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

@DisplayName("智能家居设备控制 UI 自动化测试 (Selenium)")
class SmartHomeUITest extends SeleniumBaseTest {

    @Nested
    @DisplayName("登录页面测试")
    class LoginPage {

        @Test
        @DisplayName("正向用例：正确凭证登录 → 跳转到仪表盘")
        void shouldLoginSuccessfully() {
            driver.get(BASE_URL + "/login");
            WebElement usernameInput = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(By.cssSelector("input[placeholder*='用户名']")));
            usernameInput.sendKeys("zhangsan");

            WebElement passwordInput = driver.findElement(By.cssSelector("input[placeholder*='密码']"));
            passwordInput.sendKeys("123456");

            driver.findElement(By.cssSelector("button[type='submit']")).click();

            wait.until(ExpectedConditions.urlContains("/dashboard"));
            assertTrue(driver.getCurrentUrl().contains("/dashboard"));
        }

        @Test
        @DisplayName("异常用例：错误密码 → 显示错误提示")
        void shouldShowErrorOnWrongPassword() {
            driver.get(BASE_URL + "/login");
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("input[placeholder*='用户名']")))
                    .sendKeys("zhangsan");

            driver.findElement(By.cssSelector("input[placeholder*='密码']")).sendKeys("wrongpassword");
            driver.findElement(By.cssSelector("button[type='submit']")).click();

            WebElement errorEl = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".bg-red-50, .text-red-500")));
            assertTrue(errorEl.getText().contains("用户名或密码错误") || errorEl.getText().contains("登录失败"));
        }

        @Test
        @DisplayName("异常用例：空用户名 → 提示输入")
        void shouldShowErrorOnEmptyInput() {
            driver.get(BASE_URL + "/login");
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("input[placeholder*='用户名']")));
            driver.findElement(By.cssSelector("button[type='submit']")).click();

            WebElement errorEl = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".bg-red-50, .text-red-500")));
            assertFalse(errorEl.getText().isEmpty());
        }
    }

    @Nested
    @DisplayName("仪表盘页面测试")
    class Dashboard {

        @Test
        @DisplayName("正向用例：登录后显示设备列表")
        void shouldDisplayDeviceListAfterLogin() {
            login("zhangsan", "123456");

            wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".grid")));
            List<WebElement> deviceCards = driver.findElements(By.cssSelector(".grid > div"));
            assertFalse(deviceCards.isEmpty(), "设备列表不应为空");
        }

        @Test
        @DisplayName("正向用例：显示统计卡片")
        void shouldDisplayStatsCards() {
            login("zhangsan", "123456");

            wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".grid")));
            List<WebElement> statCards = driver.findElements(By.cssSelector(".grid-cols-1.sm\\:grid-cols-3 > div, .grid.grid-cols-1 > div:first-child"));
            assertTrue(driver.getPageSource().contains("设备总数"));
            assertTrue(driver.getPageSource().contains("已开启"));
            assertTrue(driver.getPageSource().contains("房间数"));
        }

        @Test
        @DisplayName("异常用例：未登录访问仪表盘 → 跳转到登录页")
        void shouldRedirectToLoginWhenNotAuthenticated() {
            driver.get(BASE_URL + "/dashboard");
            wait.until(ExpectedConditions.urlContains("/login"));
            assertTrue(driver.getCurrentUrl().contains("/login"));
        }
    }

    @Nested
    @DisplayName("设备开关测试")
    class DeviceToggle {

        @Test
        @DisplayName("正向用例：切换设备开关")
        void shouldToggleDeviceStatus() {
            login("zhangsan", "123456");

            wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".grid")));
            List<WebElement> toggleLabels = driver.findElements(By.cssSelector("label.cursor-pointer"));
            if (toggleLabels.isEmpty()) {
                fail("未找到设备开关元素");
            }

            WebElement firstLabel = toggleLabels.get(0);
            WebElement checkbox = firstLabel.findElement(By.cssSelector("input[type='checkbox']"));
            boolean wasChecked = checkbox.isSelected();
            firstLabel.click();

            sleep(2000);

            checkbox = firstLabel.findElement(By.cssSelector("input[type='checkbox']"));
            boolean isChecked = checkbox.isSelected();
            assertNotEquals(wasChecked, isChecked, "开关状态应切换");
        }
    }

    @Nested
    @DisplayName("添加设备测试")
    class AddDevice {

        @Test
        @DisplayName("正向用例：添加新设备")
        void shouldAddNewDevice() {
            login("zhangsan", "123456");

            wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".grid")));
            WebElement addBtn = wait.until(
                    ExpectedConditions.elementToBeClickable(By.cssSelector("button")));
            List<WebElement> buttons = driver.findElements(By.cssSelector("button"));
            WebElement addDeviceBtn = null;
            for (WebElement btn : buttons) {
                if (btn.getText().contains("添加设备") || btn.getText().contains("添加")) {
                    addDeviceBtn = btn;
                    break;
                }
            }
            assertNotNull(addDeviceBtn, "应找到添加设备按钮");
            addDeviceBtn.click();

            wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("input[placeholder*='走廊感应灯']")))
                    .sendKeys("Selenium测试风扇");

            List<WebElement> selects = driver.findElements(By.cssSelector("select"));
            if (!selects.isEmpty()) {
                selects.get(0).sendKeys("FAN");
            }

            WebElement roomInput = driver.findElement(By.cssSelector("input[placeholder*='客厅、主卧']"));
            roomInput.clear();
            roomInput.sendKeys("测试房间");

            List<WebElement> confirmBtns = driver.findElements(By.cssSelector("button"));
            for (WebElement btn : confirmBtns) {
                if (btn.getText().contains("确认")) {
                    btn.click();
                    break;
                }
            }

            sleep(2000);

            assertTrue(driver.getPageSource().contains("Selenium测试风扇") || driver.getPageSource().contains("测试房间"),
                    "新添加的设备应出现在页面中");
        }
    }

    @Nested
    @DisplayName("退出登录测试")
    class Logout {

        @Test
        @DisplayName("正向用例：退出登录 → 返回登录页")
        void shouldLogoutSuccessfully() {
            login("zhangsan", "123456");

            wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".grid")));
            List<WebElement> buttons = driver.findElements(By.cssSelector("button"));
            WebElement logoutBtn = null;
            for (WebElement btn : buttons) {
                if (btn.getText().contains("退出")) {
                    logoutBtn = btn;
                    break;
                }
            }
            assertNotNull(logoutBtn, "应找到退出按钮");
            logoutBtn.click();

            wait.until(ExpectedConditions.urlContains("/login"));
            assertTrue(driver.getCurrentUrl().contains("/login"));
        }
    }

    private void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
