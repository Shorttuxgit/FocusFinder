using System.Threading.Tasks;
using Microsoft.Playwright;
using System;
using System.IO;



namespace FocusCSh.Services
{
    
public class BrowserLogin
{
    
    
    public async Task StartAsync(){
        
        using var playwright = await Playwright.CreateAsync();
        await using var browser = await playwright.Chromium.LaunchAsync(new BrowserTypeLaunchOptions {Headless = false});
        var page = await browser.NewPageAsync();

        await page.GotoAsync("https://focus.barton.ac.uk/saml/login");
        await page.WaitForURLAsync("**focus.barton.ac.uk/student-focus/**", new() {Timeout = 0});
        

        page.Response += async (_, response) =>
        {
            if (response.Status == 200 && response.Headers.TryGetValue("content-type", out var contentType) && contentType.Contains("application/json", StringComparison.OrdinalIgnoreCase))
            {
                try
                {
                    string json = await response.TextAsync();

                    Console.WriteLine(json);
                    File.WriteAllText("timetable.json", json);
                }
                catch
                {
                    Console.WriteLine("IT DIDNT WORK!");
                    
                }
            }
        
        }; //oh to my dearest compatriot.
        string timetableUrl = page.Url.Substring(0,page.Url.LastIndexOf("/")) +  "/timetable";
        await page.GotoAsync(timetableUrl);
        await page.WaitForURLAsync(timetableUrl);
        await Task.Delay(1000);
        await browser.CloseAsync();


        

    }
}
}





        
    
    


