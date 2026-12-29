(ns clojurelings.interop2
  (:import [java.time LocalDate])
  (:require [clojure.test :refer [deftest is]]))

;; Never use floating-point doubles for money! `0.1 + 0.2` is `0.30000000000000004`.
;; Clojure gives you exact `BigDecimal` literals with the `M` suffix (`0.1M`).
;; And `java.time.LocalDate` gives you immutable calendar dates!

;; TODO: Fix `exact-total` using BigDecimal literals (`M`) so `0.1M + 0.2M = 0.3M`.
(def exact-total (+ 0.1 0.2))

;; TODO: Return the `LocalDate` that is `days` after `(LocalDate/of year month day)`
;; formatted as an ISO string (`str`).
(defn add-days [year month day days]
  ___)

;; TODO: Return true if ISO date string `a` is strictly before ISO date string `b`
;; using `LocalDate/parse` and `.isBefore`.
(defn date-before? [a b]
  ___)

;; Don't change the tests below!
(deftest bigdecimal-and-javatime-test
  (is (= 0.3M exact-total))
  (is (instance? BigDecimal exact-total))
  (is (= "2026-03-01" (add-days 2026 2 27 2)))
  (is (true? (date-before? "2026-01-10" "2026-01-11")))
  (is (false? (date-before? "2026-05-01" "2026-01-01"))))
