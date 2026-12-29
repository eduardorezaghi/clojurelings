(ns clojurelings.threading3
  (:require [clojure.string :as str]
            [clojure.test :refer [deftest is]]))

(defn normalized-city [user]
  (some-> user :address :city str/trim str/upper-case))

(defn clean-text [s opts]
  (cond-> s
    (:trim? opts)  str/trim
    (:upper? opts) str/upper-case))

(def stats
  (juxt #(apply min %) #(apply max %) count))

(deftest advanced-threading-and-comp-test
  (is (= "RECIFE" (normalized-city {:address {:city "  recife "}})))
  (is (nil? (normalized-city {:address {}})))
  (is (nil? (normalized-city nil)))
  (is (= "HELLO" (clean-text "  hello  " {:trim? true :upper? true})))
  (is (= "  HELLO  " (clean-text "  hello  " {:upper? true})))
  (is (= [2 9 4] (stats [5 2 9 4]))))
