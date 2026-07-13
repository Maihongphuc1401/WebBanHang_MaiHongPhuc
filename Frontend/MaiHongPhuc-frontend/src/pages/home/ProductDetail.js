import React, { useEffect, useState } from "react";
import { useParams, Link } from "react-router-dom";
import productService from "../../services/productService";
import httpAxios from "../../services/httpAxios";
import cartService from "../../services/cartService";
import { useAuth } from "../../contexts/AuthContext";
import "./ProductDetail.css";
import { FaShoppingCart } from "react-icons/fa";

const ProductDetail = () => {
  const { id } = useParams();
  const { user } = useAuth();
  const [product, setProduct] = useState(null);
  const [mainImage, setMainImage] = useState("");
  const [relatedProducts, setRelatedProducts] = useState([]);
  const [loading, setLoading] = useState(true);

  // 🔹 Lấy chi tiết sản phẩm
  useEffect(() => {
    const fetchProduct = async () => {
      try {
        const res = await productService.getProductById(id);
        setProduct(res);

        const baseUrl = "http://localhost:8080";
        const imageSrc =
          res.image?.startsWith("http") || res.image?.startsWith("https")
            ? res.image
            : `${baseUrl}${res.image || "/images/default.png"}`;
        setMainImage(imageSrc);

        if (res.categoryId) {
          const relatedRes = await productService.getAllProducts(0, 12);
          const sameCategory = relatedRes.content?.filter(
            (p) => p.categoryId === res.categoryId && p.productId !== res.productId
          );
          setRelatedProducts(sameCategory || []);
        }
      } catch (err) {
        console.error("❌ Lỗi tải sản phẩm:", err);
      } finally {
        setLoading(false);
      }
    };
    fetchProduct();
  }, [id]);

  // ✅ Thêm sản phẩm vào giỏ
  const handleAddToCart = async () => {
  try {
    if (!user?.userId) {
      alert("⚠️ Vui lòng đăng nhập để thêm sản phẩm vào giỏ hàng!");
      return;
    }

    // 🔹 Lấy giỏ hàng hiện có hoặc tạo mới
    let cart;
    try {
      cart = await cartService.getCartByUser(user.userId);
    } catch {
      cart = await cartService.createCartForUser(user.userId);
    }

    const cartId = cart.cartId || cart.id;
    if (!cartId) {
      alert("Không tìm thấy giỏ hàng để thêm sản phẩm.");
      return;
    }

    // 🔹 Gọi API thêm sản phẩm vào giỏ (đúng route backend)
    await cartService.addProductToCart(cartId, product.productId, 1);

    alert(`✅ Đã thêm "${product.productName}" vào giỏ hàng!`);
  } catch (err) {
    console.error("❌ Lỗi khi thêm sản phẩm vào giỏ:", err);
    alert("Không thể thêm sản phẩm vào giỏ hàng.");
  }
};

  if (loading) return <p className="loading-text">Đang tải chi tiết sản phẩm...</p>;
  if (!product) return <p className="error-text">Không tìm thấy sản phẩm</p>;

  return (
    <div className="container py-5">
      <div className="product-detail">
        {/* Ảnh chính */}
        <div className="product-image-section">
          <div className="main-image-box">
            <img src={mainImage} alt={product.productName} className="main-product-image" />
          </div>
        </div>

        {/* Thông tin sản phẩm */}
        <div className="product-info-section">
          <h2 className="product-title">{product.productName}</h2>
          <p className="category-text">{product.categoryName}</p>

          <div className="price-wrapper">
            {product.discount > 0 ? (
              <>
                <span className="old-price">{product.productPrice.toLocaleString()}₫</span>
                <span className="new-price">{product.specialPrice.toLocaleString()}₫</span>
              </>
            ) : (
              <span className="new-price">{product.productPrice.toLocaleString()}₫</span>
            )}
          </div>

          <p className="product-desc">{product.description}</p>

          {/* ✅ Nút thêm vào giỏ */}
          <button className="add-to-cart-btn" onClick={handleAddToCart}>
            <FaShoppingCart /> Thêm vào giỏ
          </button>
        </div>
      </div>

      {/* ===== SẢN PHẨM CÙNG DANH MỤC ===== */}
      {relatedProducts.length > 0 && (
        <div className="related-section mt-5">
          <h4 className="related-title">Sản phẩm cùng danh mục</h4>
          <div className="related-row">
            {relatedProducts.map((p) => {
              const baseUrl = "http://localhost:8080";
              const imageSrc =
                p.image?.startsWith("http") || p.image?.startsWith("https")
                  ? p.image
                  : `${baseUrl}${p.image || "/images/default.png"}`;
              return (
                <div key={p.productId} className="related-item">
                  <div className="related-img-box">
                    <img src={imageSrc} alt={p.productName} className="related-img" />
                  </div>
                  <div className="related-info">
                    <p className="related-category">{p.categoryName}</p>
                    <h6 className="related-name">{p.productName}</h6>
                    <p className="related-price">{p.specialPrice?.toLocaleString()}₫</p>
                  </div>
                </div>
              );
            })}
          </div>
        </div>
      )}
    </div>
  );
};

export default ProductDetail;
