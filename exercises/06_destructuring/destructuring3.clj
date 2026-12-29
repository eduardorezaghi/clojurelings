(ns clojurelings.destructuring3
  (:require [clojure.test :refer [deftest is]]))

;; Destructuring composes arbitrarily: maps inside vectors, vectors inside
;; maps, and optional keyword arguments `[x & {:keys [...]}]`.

;; TODO: Destructure a transaction `{:account {:owner ...} :coords [lat lon]}`
;; to return `[owner lat lon]`.
(defn extract-tx-info [___]
  [owner lat lon])

;; TODO: Accept `amount` plus optional keyword args `:currency` (default `:USD`)
;; and `:precision` (default 2), returning `{:amount amount :currency currency :precision precision}`.
(defn format-money [amount & ___]
  {:amount amount
   :currency currency
   :precision precision})

;; Don't change the tests below!
(deftest nested-and-kwargs-destructuring-test
  (is (= ["Ada" 51.5 -0.1]
         (extract-tx-info {:account {:owner "Ada"} :coords [51.5 -0.1]})))
  (is (= {:amount 100 :currency :USD :precision 2}
         (format-money 100)))
  (is (= {:amount 500 :currency :BRL :precision 0}
         (format-money 500 :currency :BRL :precision 0))))
