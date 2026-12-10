using CommunityToolkit.Mvvm.ComponentModel;

namespace FocusCSh.ViewModels;

public partial class MainViewModel : ViewModelBase
{
    [ObservableProperty]
    public partial string RobertPattinson { get; set; } = "It not AI... ITS Robert Pattinson!!!!";
}
