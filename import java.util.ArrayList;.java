import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

// ==========================================
// 1. Interface: واجهة الدفع (Polymorphism & Abstraction)
// ==========================================
interface Payable
{
    boolean pay(double amount);
}

// ==========================================
// 2. Abstract Class: الصنف الأساسي للمنتجات (Encapsulation & Abstraction)
// ==========================================
abstract class Product
{
    private int id;
    private String name;
    private double price;
    private int stockQuantity; //كميه المخزون

    public Product(int id, String name, double price, int stockQuantity)
    {
        this.id = id;
        setName(name);
        setPrice(price);
        setStockQuantity(stockQuantity);
    }

    public int getId()
    {
        return id;
    }

    public String getName()
    {
        return name;
    }

    public void setName(String name)
    {
        if (name != null && !name.trim().isEmpty())
        {
            this.name = name;
        }
        else
        {
            this.name = "Unknown Product";
        }
    }

    public double getPrice()
    {
        return price;
    }

    public void setPrice(double price)
    {
        if (price >= 0)
        {
            this.price = price;
        }
        else
        {
            System.out.println("تنبيه: السعر لا يمكن أن يكون سالباً.");
            this.price = 0.0;
        }
    }

    public int getStockQuantity()
    {
        return stockQuantity;
    }

    public void setStockQuantity(int stockQuantity)
    {
        if (stockQuantity >= 0)
        {
            this.stockQuantity = stockQuantity;
        }
        else
        {
            this.stockQuantity = 0;
        }
    }

    public void reduceStock(int quantity)
    {
        if (quantity <= this.stockQuantity)
        {
            this.stockQuantity -= quantity;
        }
    }

    // دوال مجردة تلزم الفئات المشتقة بإعادة تعريفها
    public abstract String getDetails();
    public abstract double calculateDiscountPrice(double discountRate);
}

// ==========================================
// 3. Subclass: صنف الهاتف (Inheritance & Overriding)
// ==========================================
class Phone extends Product
{
    private String imei;
    private int storageGb;

    public Phone(int id, String name, double price, int stockQuantity, String imei, int storageGb)
    {
        super(id, name, price, stockQuantity);
        this.imei = imei;
        this.storageGb = storageGb;
    }

    public String getImei()
    {
        return imei;
    }

    public int getStorageGb()
    {
        return storageGb;
    }

    @Override
    public String getDetails()
    {
        return "هاتف: " + getName() + " | الذاكرة: " + storageGb + "GB | IMEI: " + imei + " | السعر: " + getPrice() + "$ | المتوفر: " + getStockQuantity();
    }

    @Override
    public double calculateDiscountPrice(double discountRate)
    {
        return getPrice() - (getPrice() * (discountRate / 100.0));
    }
}

// ==========================================
// 4. Subclass: صنف الملحقات (Inheritance & Overriding)
// ==========================================
class Accessory extends Product
{
    private String type;

    public Accessory(int id, String name, double price, int stockQuantity, String type)
    {
        super(id, name, price, stockQuantity);
        this.type = type;
    }

    public String getType()
    {
        return type;
    }

    @Override
    public String getDetails()
    {
        return "ملحق: " + getName() + " (" + type + ") | السعر: " + getPrice() + "$ | المتوفر: " + getStockQuantity();
    }

    @Override
    public double calculateDiscountPrice(double discountRate)
    {
        double totalDiscount = discountRate + 5.0;
        return getPrice() - (getPrice() * (totalDiscount / 100.0));
    }
}

// ==========================================
// 5. Payment Classes: تطبيق الواجهة (Interface Implementation)
// ==========================================
class CashPayment implements Payable
{
    @Override
    public boolean pay(double amount)
    {
        System.out.println(">> تم استلام المبلغ نقداً بنجاح: " + amount + " $");
        return true;
    }
}

class CardPayment implements Payable
{
    private String cardNumber;

    public CardPayment(String cardNumber)
    {
        this.cardNumber = cardNumber;
    }

    @Override
    public boolean pay(double amount)
    {
        System.out.println(">> تم خصم مبلغ " + amount + " $ بنجاح من البطاقة رقم: " + cardNumber);
        return true;
    }
}

// ==========================================
// 6. Customer: صنف العميل (Encapsulation)
// ==========================================
class Customer
{
    private String name;
    private String phone;

    public Customer(String name, String phone)
    {
        this.name = name;
        this.phone = phone;
    }

    public String getName()
    {
        return name;
    }

    public String getPhone() {
        return phone;
    }
}

// ==========================================
// 7. InvoiceItem: بند الفاتورة (Composition Component)
// ==========================================
class InvoiceItem
{
    private Product product;
    private int quantity;

    public InvoiceItem(Product product, int quantity)
    {
        this.product = product;
        this.quantity = quantity;
    }

    public double getSubtotal()
    {
        return product.getPrice() * quantity;
    }

    public Product getProduct()
    {
        return product;
    }

    public int getQuantity()
    {
        return quantity;
    }
}

// ==========================================
// 8. Invoice: صنف الفاتورة (Composition & Overloading)
// ==========================================
class Invoice
{
    private static int counter = 1000;
    private int invoiceId;
    private Customer customer;
    private List<InvoiceItem> items;

    public Invoice(Customer customer)
    {
        this.invoiceId = ++counter;
        this.customer = customer;
        this.items = new ArrayList<>();
    }

    public boolean addItem(Product product, int quantity)
    {
        if (product.getStockQuantity() >= quantity)
        {
            items.add(new InvoiceItem(product, quantity));
            product.reduceStock(quantity);
            System.out.println(">> تمت إضافة (" + quantity + ") من [" + product.getName() + "] إلى السلة بنجاح.");
            return true;
        }
        else
        {
            System.out.println(">> عذراً، الكمية المتوفرة في المخزن غير كافية! المتوفر فقط: " + product.getStockQuantity());
            return false;
        }
    }

    public void addItem(Product product)
    {
        addItem(product, 1);
    }

    public double calculateTotal()
    {
        double total = 0.0;
        for (InvoiceItem item : items)
        {
            total += item.getSubtotal();
        }
        return total;
    }

    public int getItemsCount()
    {
        return items.size();
    }

    public void printInvoice(Payable paymentMethod)
    {
        System.out.println("\n================= فاتورة مبيعات رقم #" + invoiceId + " =================");
        System.out.println("العميل: " + customer.getName() + " | الهاتف: " + customer.getPhone());
        System.out.println("---------------------------------------------------------");
        for (InvoiceItem item : items)
        {
            System.out.println("- " + item.getProduct().getName() +
                    " | الكمية: " + item.getQuantity() +
                    " | الإجمالي: " + item.getSubtotal() + "$");
        }
        double total = calculateTotal();
        System.out.println("---------------------------------------------------------");
        System.out.println("المبلغ الإجمالي المستحق: " + total + "$");
        paymentMethod.pay(total);
        System.out.println("=========================================================\n");
    }
}

// ==========================================
// 9. Main: البرنامج التفاعلي بالكامل (Interactive Console)
// ==========================================
public class Main {
    public static void main(String[] args)
    {
        Scanner scanner = new Scanner(System.in);

        // تجهيز المنتجات المعروضة في المتجر
        List<Product> storeInventory = new ArrayList<>();
        storeInventory.add(new Phone(1, "iPhone 15 Pro", 1100.0, 5, "356789123456789", 256));
        storeInventory.add(new Phone(2, "Samsung Galaxy S24", 950.0, 8, "864210987654321", 128));
        storeInventory.add(new Phone(3, "Xiaomi 14", 650.0, 10, "998877665544332", 256));
        storeInventory.add(new Accessory(4, "شاحن أصلي سريع 20W", 25.0, 20, "شاحن"));
        storeInventory.add(new Accessory(5, "سماعات لاسلكية Pro", 50.0, 15, "صوتيات"));
        storeInventory.add(new Accessory(6, "كفر حماية ضد الصدمات", 15.0, 30, "حماية"));

        System.out.println("==================================================");
        System.out.println("     مرحباً بك في نظام متجر الهواتف الذكية       ");
        System.out.println("==================================================");

        // إدخال بيانات العميل
        System.out.print("الرجاء إدخال اسم العميل: ");
        String custName = scanner.nextLine();
        System.out.print("الرجاء إدخال رقم الهاتف: ");
        String custPhone = scanner.nextLine();

        Customer customer = new Customer(custName, custPhone);
        Invoice invoice = new Invoice(customer);

        boolean shopping = true;
        while (shopping)
        {
            System.out.println("\n----------------- قائمة المنتجات المتوفرة -----------------");
            for (int i = 0; i < storeInventory.size(); i++)
            {
                Product p = storeInventory.get(i);
                System.out.println((i + 1) + ". " + p.getDetails());
            }
            System.out.println((storeInventory.size() + 1) + ". [إنهاء التسوق والانتقال للدفع]");
            System.out.println("0. [إلغاء الطلب والخروج]");
            System.out.print("اختر رقم الخيار المطلوب: ");

            int choice = scanner.nextInt();

            if (choice > 0 && choice <= storeInventory.size())
            {
                Product selectedProduct = storeInventory.get(choice - 1);

                System.out.print("أدخل الكمية المطلوبة من (" + selectedProduct.getName() + "): ");
                int qty = scanner.nextInt();

                if (qty <= 0) {
                    System.out.println(">> خطأ: الكمية يجب أن تكون أكبر من صفر.");
                } else {
                    invoice.addItem(selectedProduct, qty);
                }
            }
            else if (choice == storeInventory.size() + 1)
            {
                if (invoice.getItemsCount() == 0)
                {
                    System.out.println(">> السلة فارغة! الرجاء اختيار منتج واحد على الأقل.");
                }
                else
                {
                    shopping = false;
                }
            }
            else if (choice == 0)
            {
                System.out.println(">> تم إلغاء العملية. شكراً لزيارتك!");
                scanner.close();
                return;
            }
            else
            {
                System.out.println(">> خيار غير صحيح، حاول مرة أخرى.");
            }
        }

        // شاشة الدفع
        System.out.println("\n----------------- طريقة الدفع -----------------");
        System.out.println("1. الدفع نقداً (Cash)");
        System.out.println("2. الدفع بالبطاقة الإلكترونية (Card)");
        System.out.print("اختر وسيلة الدفع (1 أو 2): ");
        int payChoice = scanner.nextInt();
        scanner.nextLine(); // تفريغ السطر

        Payable paymentMethod;
        if (payChoice == 2)
        {
            System.out.print("أدخل رقم البطاقة البنكية: ");
            String cardNum = scanner.nextLine();
            paymentMethod = new CardPayment(cardNum);
        }
        else
        {
            paymentMethod = new CashPayment();
        }

        // طباعة الفاتورة النهائية وتنفيذ الدفع
        invoice.printInvoice(paymentMethod);

        System.out.println("تمت المعاملة بنجاح، نتمنى لك يوماً سعيداً!");
        scanner.close();
    }