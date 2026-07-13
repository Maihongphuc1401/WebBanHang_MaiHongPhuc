import React, { useEffect, useState } from "react";
import "./Recommended.css";
import { Link } from "react-router-dom";
import { useCart } from "../../contexts/CartContext";
import productService from "../../services/productService";
import { FaShoppingCart, FaEye, FaSearch } from "react-icons/fa";

const Recommended = () => {
  const [products, setProducts] = useState([]);
  const [categories, setCategories] = useState([]);
  const [selectedCategory, setSelectedCategory] = useState("All");
  const [searchTerm, setSearchTerm] = useState("");
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(1);
  const [fade, setFade] = useState(false);
  const { addToCart } = useCart(); // ✅ Lấy hàm từ CartContext

  // 🧠 Lấy sản phẩm (9 sản phẩm/trang)
  const fetchProducts = async () => {
    try {
      const res = await productService.getAllProducts(page, 9);
      if (res && res.content) {
        setProducts(res.content);
        setTotalPages(res.totalPages || 1);
      } else {
        setProducts([]);
      }
    } catch (err) {
      console.error("❌ Lỗi tải sản phẩm:", err);
    }
  };

  useEffect(() => {
    fetchProducts();
  }, [page]);

  // ✅ Lấy danh mục tất cả sản phẩm
  useEffect(() => {
    const fetchAllCategories = async () => {
      try {
        let allProducts = [];
        let currentPage = 0;
        let totalPages = 1;

        do {
          const res = await productService.getAllProducts(currentPage, 50);
          if (res && res.content) {
            allProducts = [...allProducts, ...res.content];
            totalPages = res.totalPages;
            currentPage++;
          } else break;
        } while (currentPage < totalPages);

        const uniqueCategories = Array.from(
          new Set(allProducts.map((p) => p.categoryName))
        ).filter(Boolean);

        const formatted = uniqueCategories.map((name, index) => ({
          categoryId: index + 1,
          categoryName: name,
        }));

        setCategories(formatted);
      } catch (err) {
        console.error("❌ Lỗi khi tải danh mục:", err);
      }
    };
    fetchAllCategories();
  }, []);

  // 🧩 Lọc sản phẩm theo danh mục + từ khóa
  const filteredProducts = products.filter((p) => {
    const nameMatch = p.productName
      ?.toLowerCase()
      .includes(searchTerm.toLowerCase());
    const categoryMatch = p.categoryName
      ?.toLowerCase()
      .includes(searchTerm.toLowerCase());
    const inCategory =
      selectedCategory === "All" ||
      (p.categoryName || "")
        .trim()
        .toLowerCase() === selectedCategory.trim().toLowerCase();
    return (nameMatch || categoryMatch) && inCategory;
  });

  // 🧭 Chuyển trang
  const changePage = (newPage) => {
    setFade(true);
    setTimeout(() => {
      setPage(newPage);
      setFade(false);
    }, 250);
  };

  return (
    <section className="recommended container py-5">
      {/* ===== Tiêu đề ===== */}
      <div className="text-center mb-5">
        <h2 className="fw-bold text-dark mb-2">🔥 Sản phẩm nổi bật</h2>
        <p className="text-secondary">
          Những sản phẩm được yêu thích và bán chạy nhất 💥
        </p>
      </div>

      {/* ===== Thanh tìm kiếm + lọc danh mục ===== */}
      <div className="search-filter-wrapper mb-4">
        <div className="search-bar">
          <FaSearch className="search-icon" />
          <input
            type="text"
            placeholder="Tìm theo tên sản phẩm hoặc danh mục..."
            value={searchTerm}
            onChange={(e) => setSearchTerm(e.target.value)}
          />
        </div>

        <select
          className="category-select"
          value={selectedCategory}
          onChange={(e) => setSelectedCategory(e.target.value)}
        >
          <option value="All">Tất cả danh mục</option>
          {categories.length > 0 ? (
            categories.map((c) => (
              <option key={c.categoryId} value={c.categoryName}>
                {c.categoryName}
              </option>
            ))
          ) : (
            <option disabled>Đang tải...</option>
          )}
        </select>
      </div>

      {/* ===== Lưới sản phẩm ===== */}
      <div className={`grid-products ${fade ? "fade-out" : ""}`}>
        {filteredProducts.length === 0 ? (
          <p className="text-center text-muted">
            Không có sản phẩm nào phù hợp
          </p>
        ) : (
          filteredProducts.map((p) => {
            const price = p.productPrice ?? 0;
            const special = p.specialPrice ?? price;
            const discount = p.discount ?? 0;
            const baseUrl = "http://localhost:8080";
            const imageSrc =
              p.image?.startsWith("http") || p.image?.startsWith("https")
                ? p.image
                : `${baseUrl}${p.image || "/images/default.png"}`;

            return (
              <div key={p.productId} className="product-card">
                {/* Giảm giá badge */}
                {discount > 0 && (
                  <span className="discount-badge">-{discount}%</span>
                )}

                {/* Ảnh sản phẩm + overlay */}
                <div className="image-box-admin">
                  <div className="image-wrapper">
                    <img
                      src={imageSrc}
                      alt={p.productName}
                      className="product-img-admin"
                    />
                  </div>

                  <div className="overlay">
                    {/* Xem chi tiết */}
                    <Link to={`/product/${p.productId}`} className="view-btn">
                      <FaEye /> Xem
                    </Link>

                    {/* Thêm giỏ hàng */}
                    <button
                      className="cart-btn"
                      onClick={() => addToCart(p)}
                    >
                      <FaShoppingCart /> Giỏ
                    </button>
                  </div>
                </div>

                {/* Thông tin sản phẩm */}
                <div className="info-box text-center">
                  <h5 className="product-name">{p.productName}</h5>
                  <p className="category-name">
                    {p.categoryName || "Danh mục"}
                  </p>
                  <div className="price-box">
                    {discount > 0 && special < price ? (
                      <>
                        <span className="old-price">
                          {price.toLocaleString()}₫
                        </span>
                        <span className="new-price text-danger fw-bold">
                          {special.toLocaleString()}₫
                        </span>
                      </>
                    ) : (
                      <span className="new-price text-success fw-bold">
                        {price.toLocaleString()}₫
                      </span>
                    )}
                  </div>
                </div>
              </div>
            );
          })
        )}
      </div>

      {/* ===== Phân trang ===== */}
      <div className="pagination text-center mt-5">
        <button
          className="page-btn"
          onClick={() => changePage(Math.max(page - 1, 0))}
          disabled={page === 0}
        >
          ← Trang trước
        </button>

        <span className="page-info">
          Trang {page + 1} / {totalPages}
        </span>

        <button
          className="page-btn"
          onClick={() =>
            changePage(page + 1 < totalPages ? page + 1 : page)
          }
          disabled={page + 1 >= totalPages}
        >
          Trang sau →
        </button>
      </div>
    </section>
  );
};

export default Recommended;
