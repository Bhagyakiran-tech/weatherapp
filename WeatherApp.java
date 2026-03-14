import java.util.Scanner;

public class WeatherApp {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.print("Enter city name: ");
        String city = sc.nextLine();

        try {
            String summaryJson = WeatherService.getWeatherSummaryJson(city);
            System.out.println("\nWeather Summary (JSON)");
            System.out.println(summaryJson);
        } catch (Exception e) {
            System.out.println("Error retrieving weather data");
            e.printStackTrace();
        } finally {
            sc.close();
        }
    }
}
