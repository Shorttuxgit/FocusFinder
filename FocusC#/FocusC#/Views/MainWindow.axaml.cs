using Avalonia.Controls;
using Avalonia.Interactivity;
using System.Diagnostics;
using Microsoft.Playwright;
using System;
using FocusCSh.Services;
using System.Threading.Tasks;


namespace GetStartedApp.Views;

public partial class MainWindow : Window
{

    private readonly BrowserLogin test = new BrowserLogin();
    


    public MainWindow()
    {
        InitializeComponent();
    }
    private void Button_OnClick(object? sender, RoutedEventArgs e)
    {
        Console.WriteLine(Celsius.Text);
        Console.WriteLine(Bingus.Text);
        int? celsius = int.Parse(Celsius.Text);
        int? fahrenheit = int.Parse(Bingus.Text);
        int? convfahrenheit = (celsius * 9 / 5) + 32;
        int? convcelsius = (fahrenheit * 5 / 9) - 32;
        int? covfahrenheit = int.Parse(Bingus.Text);
        test.StartAsync();
        Celsius.Text = convcelsius.ToString();
        Bingus.Text = convfahrenheit.ToString();
        
    }
}

