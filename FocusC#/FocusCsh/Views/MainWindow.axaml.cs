using Avalonia.Controls;
using Avalonia.Interactivity;
using FocusCSh.Services;
namespace FocusCsh.Views;


public partial class MainWindow : Window
{
    private readonly BrowserLogin test = new BrowserLogin();
    public MainWindow()
    {
        InitializeComponent();
        
    }

    private void Button_OnClick(object? sender, RoutedEventArgs e)
    {
        test.StartAsync();
        
        
    }

    


}