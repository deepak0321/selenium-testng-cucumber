package testng.tests;

import org.testng.Assert;
import org.testng.annotations.Test;
import pages.HomePage;
import pages.TabsWindowsPage;
import testng.base.BaseTest;

public class TabWindowsTest extends BaseTest {

    @Test(description = "Windows and Tabs Test")
    public void windowsTabsTest(){
        HomePage homePage = new HomePage();
        Assert.assertTrue(homePage.isPageLoaded());
        TabsWindowsPage tabsWindowsPage = homePage.goToPracticePage().goToTabsWindows();
        Assert.assertTrue(tabsWindowsPage.isPageLoaded());
        tabsWindowsPage.openNewTabA();
        Assert.assertTrue(homePage.isPageLoaded());

    }
}
