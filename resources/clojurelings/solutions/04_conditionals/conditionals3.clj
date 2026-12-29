(ns clojurelings.conditionals3
  (:require [clojure.test :refer [deftest is]]))

(defn inc-first [coll]
  (if-let [x (first coll)]
    (inc x)
    :empty))

(defn mailto-link [user]
  (when-let [email (:email user)]
    (str "mailto:" email)))

(deftest when-and-let-conditionals-test
  (is (= 8 (inc-first [7 8 9])))
  (is (= :empty (inc-first [])))
  (is (= "mailto:ada@bank.example" (mailto-link {:email "ada@bank.example"})))
  (is (nil? (mailto-link {:name "Ada"}))))
