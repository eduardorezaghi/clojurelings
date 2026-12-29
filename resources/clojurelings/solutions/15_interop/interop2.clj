(ns clojurelings.interop2
  (:import [java.time LocalDate])
  (:require [clojure.test :refer [deftest is]]))

(def exact-total (+ 0.1M 0.2M))

(defn add-days [year month day days]
  (str (.plusDays (LocalDate/of year month day) days)))

(defn date-before? [a b]
  (.isBefore (LocalDate/parse a) (LocalDate/parse b)))

(deftest bigdecimal-and-javatime-test
  (is (= 0.3M exact-total))
  (is (instance? BigDecimal exact-total))
  (is (= "2026-03-01" (add-days 2026 2 27 2)))
  (is (true? (date-before? "2026-01-10" "2026-01-11")))
  (is (false? (date-before? "2026-05-01" "2026-01-01"))))
