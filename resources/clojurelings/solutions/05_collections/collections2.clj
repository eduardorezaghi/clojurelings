(ns clojurelings.collections2
  (:require [clojure.test :refer [deftest is]]))

(defn activate [account]
  (assoc account :active true))

(defn clear-token [account]
  (dissoc account :temp-token))

(defn credit [account amount]
  (update account :balance + amount))

(defn display-name [account]
  (get account :nickname "Anonymous"))

(deftest maps-immutability-test
  (let [acc {:id 1 :balance 100 :temp-token "xyz"}]
    (is (= {:id 1 :balance 100 :temp-token "xyz" :active true}
           (activate acc)))
    (is (= {:id 1 :balance 100}
           (clear-token acc)))
    (is (= {:id 1 :balance 150 :temp-token "xyz"}
           (credit acc 50)))
    (is (= 100 (:balance acc)))
    (is (= "Anonymous" (display-name acc)))
    (is (= "Ada" (display-name (assoc acc :nickname "Ada"))))))
