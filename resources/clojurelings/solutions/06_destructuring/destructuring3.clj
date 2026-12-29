(ns clojurelings.destructuring3
  (:require [clojure.test :refer [deftest is]]))

(defn extract-tx-info [{{:keys [owner]} :account [lat lon] :coords}]
  [owner lat lon])

(defn format-money [amount & {:keys [currency precision]
                              :or {currency :USD precision 2}}]
  {:amount amount
   :currency currency
   :precision precision})

(deftest nested-and-kwargs-destructuring-test
  (is (= ["Ada" 51.5 -0.1]
         (extract-tx-info {:account {:owner "Ada"} :coords [51.5 -0.1]})))
  (is (= {:amount 100 :currency :USD :precision 2}
         (format-money 100)))
  (is (= {:amount 500 :currency :BRL :precision 0}
         (format-money 500 :currency :BRL :precision 0))))
