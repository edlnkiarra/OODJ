package service;

import java.io.IOException;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;
import model.Payment;

public class RevenueReportService {
    private static final String PAYMENTS_FILE = "data/payments.txt";
    
    // read all lines from file
    private List<String> readLines(String file){
        try{
            return Files.readAllLines(Paths.get(file));
        } catch (IOException e){
            throw new RuntimeException("Cannot read "+ file);
        }
    }
    
    // filter payments by keyword (PaymentID|BookingID|StudentID|Amount|Date|Method)
    public List<Payment> getRevenueReport(String keyword){
        String k = keyword.toLowerCase().trim();
        List<Payment> result = new ArrayList<>();
        for (String line : readLines(PAYMENTS_FILE)){
            String[] p = line.split("\\|");
            if (p.length < 6){
                continue;
            }
            Payment pay = new Payment(p[0], p[1], p[2], Double.parseDouble(p[3]), p[4], p[5]);
            if (line.toLowerCase().contains(k)){
                result.add(pay);
            }
        }
        return result;
    }
    
    // sum total amount from payment list
    public double getTotalRevenue(List<Payment> list){
        double total =0;
        for (Payment p : list){
            total += p.getAmount();
        }
        return total;
    }
}
