using Microsoft.Playwright;
using System.Diagnostics;
using System.Threading.Channels;

using var playwright = await Playwright.CreateAsync();
static async Task<IBrowser> LaunchAnyBrowserAsync(IPlaywright playwright)
{
    var options = new BrowserTypeLaunchOptions { Headless = false };

    try { 
        return await playwright.Chromium.LaunchAsync(new() { Channel = "chrome", Headless = false }); 
        }
    catch
    {}
    try {
        return await playwright.Firefox.LaunchAsync(new(){ Channel = "firefox", Headless = false });
        }
    catch{}
    try { 
        return await playwright.Chromium.LaunchAsync(new() { Channel = "msedge", Headless = false });
         }
    catch
    {}
    Microsoft.Playwright.Program.Main(new[] { "install", "chromium" });
    return await playwright.Chromium.LaunchAsync(options);
}

await using var browser = await LaunchAnyBrowserAsync(playwright);
var page = await browser.NewPageAsync();
await page.GotoAsync("https://focus.barton.ac.uk/saml/login");
await page.WaitForURLAsync("**focus.barton.ac.uk/student-focus/**", new() {Timeout = 0});
await page.ScreenshotAsync(new PageScreenshotOptions { Path = "screenshot.png" });


page.Response += async (_, response) =>
{
    if (response.Status == 200 && response.Headers.TryGetValue("content-type", out var contentType) && contentType.Contains("application/json", StringComparison.OrdinalIgnoreCase))
    {
        try
        {
            string json = await response.TextAsync();

            Console.WriteLine(json);
        }
        catch
        {
            Console.WriteLine("IT DIDNT WORK!");
            
        }
    }

};

await page.GotoAsync("https://focus.barton.ac.uk/student-focus/105783/timetable");
await page.WaitForURLAsync("https://focus.barton.ac.uk/student-focus/105783/timetable");
await page.WaitForTimeoutAsync(300);