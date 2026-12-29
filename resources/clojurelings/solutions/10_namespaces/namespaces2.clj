(ns clojurelings.namespaces2
  (:require [clojure.test :refer [deftest is]]))

(defn- secret-helper [x]
  (* x 3))

(defn public-api [x]
  (inc (secret-helper x)))

(def ^:dynamic *currency* :USD)

(defn format-price [amount]
  (str (name *currency*) " " amount))

(defn format-in-currency [curr amount]
  (binding [*currency* curr]
    (format-price amount)))

(deftest private-and-dynamic-vars-test
  (is (true? (:private (meta #'secret-helper))))
  (is (= 13 (public-api 4)))
  (is (= "USD 100" (format-price 100)))
  (is (= "EUR 100" (format-in-currency :EUR 100)))
  (is (= "USD 100" (format-price 100))))
