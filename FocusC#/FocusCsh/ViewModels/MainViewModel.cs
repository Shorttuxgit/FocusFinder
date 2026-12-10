using CommunityToolkit.Mvvm.ComponentModel;

namespace FocusCsh.ViewModels;

public partial class MainViewModel : ViewModelBase
{
    [ObservableProperty]
    public partial string Greeting { get; set; } = "Welcome to FocusFinder C#";
}
