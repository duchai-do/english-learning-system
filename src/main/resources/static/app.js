async function testConnection() {

    const result = document.getElementById("result");

    const button = document.getElementById(
        "btnTestConnection"
    );

    result.className = "";
    result.textContent = "Đang kết nối...";
    button.disabled = true;

    try {

        const response = await fetch("/api/db-test");

        if (!response.ok) {
            throw new Error("HTTP " + response.status);
        }

        const data = await response.json();

        if (data.status === "success" && data.result === 1) {

            result.className = "success";

            result.textContent =
                "Kết nối thành công!\n\n" +
                "Database: " + data.database + "\n" +
                data.message;

        } else {

            throw new Error("Dữ liệu phản hồi không hợp lệ");

        }

    } catch (error) {

        result.className = "error";

        result.textContent =
            "Kết nối thất bại!\n" + error.message;

    } finally {

        button.disabled = false;

    }
}